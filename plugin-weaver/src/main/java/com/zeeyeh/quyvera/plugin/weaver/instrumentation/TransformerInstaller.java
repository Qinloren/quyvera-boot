package com.zeeyeh.quyvera.plugin.weaver.instrumentation;

import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogType;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;
import com.zeeyeh.quyvera.plugin.weaver.logging.WeaverLogPublisher;
import com.zeeyeh.quyvera.plugin.weaver.registry.RegisteredPatch;
import com.zeeyeh.quyvera.plugin.weaver.registry.TransformPlanRegistry;
import com.zeeyeh.quyvera.plugin.weaver.transformer.QuyveraClassTransformer;

import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;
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
    private WeaverLogPublisher logPublisher = new WeaverLogPublisher(PluginLogSink.noop());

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
            throw new WeaverException(WeaverErrorCode.RETRANSFORM_UNSUPPORTED);
        }
        var candidate = new QuyveraClassTransformer(registry, hostClassLoader, hostLocation, logPublisher);
        try {
            instrumentation.addTransformer(candidate, true);
        } catch (RuntimeException | LinkageError e) {
            throw new WeaverException(WeaverErrorCode.TRANSFORMER_INSTALL_FAILED, e);
        }
        transformer = candidate;
    }

    private void requireReady() {
        if (broken) {
            throw new WeaverException(WeaverErrorCode.WEAVER_BROKEN);
        }
        if (transformer == null) {
            throw new WeaverException(WeaverErrorCode.TRANSFORMER_NOT_INSTALLED);
        }
    }


    /**
     * 用完整候选集合替换有效规则。
     * 主动定义尚未加载的目标类但不执行其静态初始化，
     * 再对所有受影响目标类进行一次批量重转换。
     * 此操作不是应用请求级原子事务。
     *
     * @param patches 候选转换规则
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
        // 在发布新规则之前执行资源级预检。
        validateCandidate(candidate);
        registry.publish(candidate);
        try {
            apply(affected, candidate.generation());
        } catch (Exception | LinkageError failure) {
            long rollbackStart = System.nanoTime();
            long rollbackGeneration = candidate.generation() + 1;
            try {
                var restored = TransformPlanRegistry.create(rollbackGeneration, old.all());
                registry.publish(restored);
                // 只恢复已定义的类；
                // 失败的首次类定义可能无法重新加载。
                restoreLoaded(affected, restored.generation());
            } catch (Exception | LinkageError rollback) {
                broken = true;
                if (failure != rollback) {
                    failure.addSuppressed(rollback);
                }
                logPublisher.publish(PluginLogType.ROLLBACK, null, rollbackGeneration, rollbackStart, rollback);
            }
            if (broken) {
                throw new WeaverException(WeaverErrorCode.ROLLBACK_FAILED, failure);
            }
            logPublisher.publish(PluginLogType.ROLLBACK, null, rollbackGeneration, rollbackStart, null);
            if (failure instanceof WeaverException exception) {
                throw exception;
            }
            throw new WeaverException(WeaverErrorCode.TRANSFORM_FAILED, "转换失败，已恢复旧规则与已加载目标类", failure);
        }
    }


    /**
     * 对候选转换规则执行资源级预检。
     *
     * @param candidate 候选规则快照
     */
    private void validateCandidate(TransformPlanRegistry.Snapshot candidate) {
        for (String name : candidate.byClass().keySet()) {
            if (!QuyveraClassTransformer.isAllowed(name)) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORBIDDEN, "禁止转换: " + name);
            }
            String resourceName = name.replace('.', '/') + ".class";
            try (InputStream in = hostClassLoader.getResourceAsStream(resourceName)) {
                if (in == null) {
                    throw new WeaverException(WeaverErrorCode.TARGET_CLASS_NOT_FOUND, "找不到目标类资源: " + name);
                }
                transformer.weave(name, in.readAllBytes(), candidate.forClass(name));
            } catch (IOException e) {
                throw new WeaverException(WeaverErrorCode.CLASS_READ_FAILED, "读取宿主类失败: " + name, e);
            } catch (WeaverException e) {
                throw e;
            } catch (RuntimeException | LinkageError e) {
                throw new WeaverException(WeaverErrorCode.TRANSFORM_FAILED, "目标类预检失败: " + name, e);
            }
        }
    }

    private void apply(Set<String> names, long generation) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        for (String name : names) {
            if (!QuyveraClassTransformer.isAllowed(name)) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORBIDDEN, "禁止转换: " + name);
            }
            Class<?> type;
            try {
                type = Class.forName(name, false, hostClassLoader);
            } catch (ClassNotFoundException e) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_NOT_FOUND, "找不到目标类: " + name, e);
            } catch (LinkageError e) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_LINKAGE_FAILED, "目标类链接失败: " + name, e);
            }
            if (!transformer.owns(type.getClassLoader(), type.getProtectionDomain())) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_NOT_OWNED, "目标类不属于宿主: " + name);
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
        try {
            for (Class<?> type : classes) {
                if (!instrumentation.isModifiableClass(type)) {
                    throw new WeaverException(WeaverErrorCode.TARGET_CLASS_UNMODIFIABLE, "不可修改类: " + type.getName());
                }
                transformer.clearOutcome(type.getName());
            }
            executeRetransformation(classes);
            for (Class<?> type : classes) {
                validateOutcome(type, generation);
            }
        } finally {
            for (Class<?> type : classes) {
                transformer.clearOutcome(type.getName());
            }
        }
    }

    /**
     * 执行JVM类重新转换并统一转换异常。
     * @param classes 待转换的目标类
     */
    private void executeRetransformation(List<Class<?>> classes) {
        try {
            instrumentation.retransformClasses(classes.toArray(Class<?>[]::new));
        } catch (UnmodifiableClassException e) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_UNMODIFIABLE, e);
        } catch (ClassFormatError e) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORMAT_INVALID, e);
        } catch (VerifyError e) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_VERIFICATION_FAILED, e);
        } catch (LinkageError e) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_LINKAGE_FAILED, e);
        } catch (RuntimeException e) {
            throw new WeaverException(WeaverErrorCode.RETRANSFORM_FAILED, e);
        }
    }

    /**
     * 校验JVM转换回调结果。
     *
     * @param type 目标类
     * @param generation 预期转换规则版本
     */
    private void validateOutcome(Class<?> type, long generation) {
        String name = type.getName();
        var result = transformer.outcome(name);
        if (result == null) {
            throw new WeaverException(WeaverErrorCode.TRANSFORM_NOT_CONFIRMED, "未收到目标类转换结果: " + name);
        }
        if (result.generation() != generation) {
            throw new WeaverException(WeaverErrorCode.TRANSFORM_NOT_CONFIRMED, "目标类转换规则版本不一致: " + name + "，预期版本: " + generation + "，实际版本: " + result.generation());
        }
        if (!result.success()) {
            throw result.failure();
        }
    }

    public synchronized void retransformClass(String className) {
        requireReady();
        if (!QuyveraClassTransformer.isAllowed(className)) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORBIDDEN, "禁止转换: " + className);
        }
        try {
            restoreLoaded(Set.of(className), registry.snapshot().generation());
        } catch (WeaverException e) {
            throw e;
        } catch (Exception | LinkageError e) {
            throw new WeaverException(WeaverErrorCode.RETRANSFORM_FAILED, "重新转换失败: " + className, e);
        }
    }

    public synchronized boolean uninstall() {
        if (transformer == null) {
            return false;
        }
        if (broken) {
            throw new WeaverException(WeaverErrorCode.WEAVER_BROKEN);
        }
        if (!registry.snapshot().all().isEmpty()) {
            throw new IllegalStateException("先清空转换规则再卸载Transformer");
        }
        boolean removed;
        try {
            removed = instrumentation.removeTransformer(transformer);
        } catch (RuntimeException | LinkageError e) {
            throw new WeaverException(WeaverErrorCode.TRANSFORMER_UNINSTALL_FAILED, e);
        }
        if (removed) {
            transformer = null;
        }
        return removed;
    }

    public synchronized void setLogSink(PluginLogSink sink) {
        if (isInstalled()) {
            throw new IllegalStateException(
                    "Transformer安装后不能修改日志接收器");
        }

        this.logPublisher = new WeaverLogPublisher(sink);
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
