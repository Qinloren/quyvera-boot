package com.zeeyeh.quyvera.plugin.weaver.transformer;

import com.zeeyeh.quyvera.plugin.weaver.injector.PatchAdviceAdapter;
import com.zeeyeh.quyvera.plugin.weaver.registry.RegisteredPatch;
import com.zeeyeh.quyvera.plugin.weaver.registry.TransformPlanRegistry;
import org.objectweb.asm.*;

import java.lang.instrument.ClassFileTransformer;
import java.net.URL;
import java.security.ProtectionDomain;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 统一Transformer：仅处理指定宿主类加载器及代码来源.
 */
public final class QuyveraClassTransformer implements ClassFileTransformer {
    /**
     * JVM转换回调记录.
     * @param generation
     * @param error 转换失败的错误信息，成功时为null
     */
    public record Outcome(long generation, String error) {
        public boolean success() {
            return error == null;
        }
    }

    private final TransformPlanRegistry registry;
    private final ClassLoader hostLoader;
    private final URL hostLocation;
    private final AtomicLong transformedClassCount = new AtomicLong();
    private final Map<String, Outcome> outcomes = new ConcurrentHashMap<>();
    private final System.Logger logger = System.getLogger(getClass().getName());

    public QuyveraClassTransformer(TransformPlanRegistry registry, ClassLoader hostLoader) {
        this(registry, hostLoader, null);
    }

    public QuyveraClassTransformer(TransformPlanRegistry registry, ClassLoader hostLoader, URL hostLocation) {
        this.registry = Objects.requireNonNull(registry);
        this.hostLoader = Objects.requireNonNull(hostLoader);
        this.hostLocation = hostLocation;
    }

    public static boolean isAllowed(String binaryName) {
        return binaryName != null && binaryName.startsWith("com.zeeyeh.quyvera.")
        && !binaryName.startsWith("com.zeeyeh.quyvera.plugin.");
    }

    public boolean owns(ClassLoader loader, ProtectionDomain domain) {
        return loader == hostLoader && (hostLocation == null || (domain != null
            && domain.getCodeSource() != null && hostLocation.equals(domain.getCodeSource().getLocation())));
    }

    public void clearOutcome(String name) {
        outcomes.remove(name);
    }

    public Outcome outcome(String name) {
        return outcomes.get(name);
    }

    /**
     * 纯转换函数；供资源级预检与JVM回调共用，不执行插件代码.
     * @param binaryName 类的二进制名称
     * @param original 类的原始字节码
     * @param patches 转换规则
     * @return 转换后的字节码，未修改则返回null
     */
    public byte[] weave(String binaryName, byte[] original, List<RegisteredPatch> patches) {
        if (patches.isEmpty()) {
            return null;
        }
        if (!isAllowed(binaryName)) {
            throw new IllegalArgumentException("禁止转换目标: " + binaryName);
        }
        ClassReader reader = new ClassReader(original);
        if (!reader.getClassName().replace('/', '.').equals(binaryName)) {
            throw new IllegalStateException("目标类资源不匹配");
        }
        ClassWriter writer = new HierarchyClassWriter(reader, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS,
            hostLoader);
        Set<String> matched = new HashSet<>();
        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                List<RegisteredPatch> rules = patches.stream().filter(p -> {
                    var t = p.definition().targetMethod();
                    return t.methodName().equals(name) && t.descriptor().equals(descriptor);
                }).toList();
                if (rules.isEmpty()) {
                    return mv;
                }
                if ((access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0 || name.equals("<init>")
                    || name.equals("<clinit>")) {
                    throw new IllegalArgumentException("不支持转换该方法: " + binaryName + "#" + name + descriptor);
                }
                return new PatchAdviceAdapter(mv, access, name, descriptor, binaryName, rules, matched);
            }
        };
        reader.accept(visitor, ClassReader.EXPAND_FRAMES);
        for (RegisteredPatch patch : patches) {
            if (!matched.contains(patch.getId())) {
                throw new IllegalStateException("未命中注入位置: " + patch.getId() + " -> "
                    + patch.definition().targetMethod());
            }
        }
        return writer.toByteArray();
    }

    @Override
    public byte[] transform(Module module, ClassLoader loader, String className,
        Class<?> classBeingRedefined, ProtectionDomain domain, byte[] bytes) {
        if (className == null || !owns(loader, domain)) {
            return null;
        }
        String name = className.replace('/', '.');
        if (!isAllowed(name)) {
            return null;
        }
        TransformPlanRegistry.Snapshot snapshot = registry.snapshot();
        List<RegisteredPatch> patches = snapshot.forClass(name);
        // 已加载类恢复原字节码时也要报告成功；无关的初次加载不记录。
        if (patches.isEmpty() && classBeingRedefined == null) {
            return null;
        }
        try {
            byte[] result = weave(name, bytes, patches);
            if (result != null) {
                transformedClassCount.incrementAndGet();
            }
            outcomes.put(name, new Outcome(snapshot.generation(), null));
            return result;
        } catch (RuntimeException | LinkageError e) {
            String message = e.getClass().getName() + ": " + e.getMessage();
            outcomes.put(name, new Outcome(snapshot.generation(), message));
            logger.log(System.Logger.Level.ERROR, "转换失败: " + name, e);
            // JVM可能忽略异常；Installer必须检查Outcome，不能以此作为事务失败信号。
            return null;
        }
    }

    public long getTransformedClassCount() {
        return transformedClassCount.get();
    }
}
