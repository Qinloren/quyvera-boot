package com.zeeyeh.quyvera.plugin.weaver.instrumentation;

import com.zeeyeh.quyvera.plugin.weaver.registry.RegisteredPatch;
import com.zeeyeh.quyvera.plugin.weaver.registry.TransformPlanRegistry;
import com.zeeyeh.quyvera.plugin.weaver.transformer.QuyveraClassTransformer;

import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.net.URL;
import java.util.*;

/**
 * 串行发布规则快照，预检资源，批量重新转换并检查回调结果.
 * @author Qinloren
 * @date 2026/12/30 13:18
 */
public final class TransformerInstaller {
    private final Instrumentation instrumentation;
    private final TransformPlanRegistry registry;
    private final ClassLoader hostClassLoader;
    private final URL hostLocation;
    private QuyveraClassTransformer transformer;
    private boolean broken;

    public TransformerInstaller(Instrumentation instrumentation, TransformPlanRegistry registry,
        ClassLoader hostClassLoader) {
        this(instrumentation, registry, hostClassLoader, null);
    }

    public TransformerInstaller(Instrumentation instrumentation, TransformPlanRegistry registry,
        ClassLoader hostClassLoader, URL hostLocation) {
        this.instrumentation = Objects.requireNonNull(instrumentation);
        this.registry = Objects.requireNonNull(registry);
        this.hostClassLoader = Objects.requireNonNull(hostClassLoader);
        this.hostLocation = hostLocation;
    }

    public synchronized void install() {
        if (transformer != null) {
            return;
        }
        if (!instrumentation.isRetransformClassesSupported()) {
            throw new IllegalStateException("JVM不支持重新转换");
        }
        var candidate = new QuyveraClassTransformer(registry, hostClassLoader, hostLocation);
        instrumentation.addTransformer(candidate, true);
        transformer = candidate;
    }

    private void requireReady() {
        if (broken) {
            throw new IllegalStateException("Weaver回滚失败，请重启宿主");
        }
        if (transformer == null) {
            throw new IllegalStateException("Transformer尚未安装");
        }
    }

    /**
     * 用完整候选集合替换有效规则。主动定义尚未加载的目标类但不执行其静态初始化，.
     * 再对所有受影响目标类进行一次批量重转换。此操作不是应用请求级原子事务。
     */
    public synchronized void replacePatches(Collection<RegisteredPatch> patches) {
        requireReady();
        var old = registry.snapshot();
        var candidate = TransformPlanRegistry.create(old.generation() + 1, patches);
        if (old.all().equals(candidate.all())) {
            return;
        }
        Set<String> affected = new TreeSet<>(old.byClass().keySet());
        affected.addAll(candidate.byClass().keySet());
        // 发布之前先对JAR/class资源执行纯转换，及时发现目标/指令不存在。
        for (String name : candidate.byClass().keySet()) {
            try (InputStream in = hostClassLoader.getResourceAsStream(name.replace('.', '/') + ".class")) {
                if (in == null) {
                    throw new IllegalArgumentException("找不到目标类资源: " + name);
                }
                transformer.weave(name, in.readAllBytes(), candidate.forClass(name));
            } catch (IOException e) {
                throw new IllegalStateException("读取宿主类失败: " + name, e);
            }
        }
        registry.publish(candidate);
        try {
            apply(affected, candidate.generation());
        } catch (Exception | LinkageError failure) {
            try {
                var restored = TransformPlanRegistry.create(candidate.generation() + 1, old.all());
                registry.publish(restored);
                // 只恢复已定义的类；失败的首次类定义可能无法重新加载。
                restoreLoaded(affected, restored.generation());
            } catch (Exception | LinkageError rollback) {
                broken = true;
                failure.addSuppressed(rollback);
            }
            throw new IllegalStateException(broken ? "转换及回滚失败，请重启宿主" : "转换失败，已恢复旧规则与已加载目标类", failure);
        }
    }

    private void apply(Set<String> names, long generation) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        for (String name : names) {
            if (!QuyveraClassTransformer.isAllowed(name)) {
                throw new IllegalArgumentException("禁止转换: " + name);
            }
            Class<?> type = Class.forName(name, false, hostClassLoader);
            if (!transformer.owns(type.getClassLoader(), type.getProtectionDomain())) {
                throw new IllegalArgumentException("目标不属于宿主: " + name);
            }
            classes.add(type);
        }
        retransform(classes, generation);
    }

    private void restoreLoaded(Set<String> names, long generation) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        for (Class<?> type : instrumentation.getAllLoadedClasses()) {
            if (names.contains(type.getName()) && transformer.owns(type.getClassLoader(), type.getProtectionDomain())) {
                classes.add(type);
            }
        }
        retransform(classes, generation);
    }

    private void retransform(List<Class<?>> classes, long generation) throws Exception {
        if (classes.isEmpty()) {
            return;
        }
        for (Class<?> type : classes) {
            if (!instrumentation.isModifiableClass(type)) {
                throw new IllegalStateException("不可修改类: " + type.getName());
            }
            transformer.clearOutcome(type.getName());
        }
        instrumentation.retransformClasses(classes.toArray(Class<?>[]::new));
        for (Class<?> type : classes) {
            var result = transformer.outcome(type.getName());
            if (result == null || result.generation() != generation || !result.success()) {
                throw new IllegalStateException("转换未确认: " + type.getName() + "; " + result);
            }
        }
    }

    public synchronized void retransformClass(String className) {
        requireReady();
        if (!QuyveraClassTransformer.isAllowed(className)) {
            throw new IllegalArgumentException("禁止转换: " + className);
        }
        try {
            restoreLoaded(Set.of(className), registry.snapshot().generation());
        } catch (Exception | LinkageError e) {
            throw new IllegalStateException("重新转换失败: " + className, e);
        }
    }

    public synchronized boolean uninstall() {
        if (transformer == null) {
            return false;
        }
        if (!registry.snapshot().all().isEmpty()) {
            throw new IllegalStateException("先清空转换规则再卸载Transformer");
        }
        boolean removed = instrumentation.removeTransformer(transformer);
        if (removed) {
            transformer = null;
        }
        return removed;
    }

    public synchronized boolean isInstalled() {
        return transformer != null;
    }

    public synchronized boolean isBroken() {
        return broken;
    }

    public TransformPlanRegistry getRegistry() {
        return registry;
    }

    public ClassLoader getHostClassLoader() {
        return hostClassLoader;
    }

    public synchronized long getTransformedClassCount() {
        return transformer == null ? 0 : transformer.getTransformedClassCount();
    }
}
