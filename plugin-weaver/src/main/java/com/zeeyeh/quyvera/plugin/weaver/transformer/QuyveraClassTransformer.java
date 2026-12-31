package com.zeeyeh.quyvera.plugin.weaver.transformer;

import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;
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
     * JVM转换回调记录。
     *
     * @param generation 转换规则版本
     * @param failure 转换失败异常，成功时为null
     */
    public record Outcome(long generation, WeaverException failure) {

        /**
         * 判断转换是否成功。
         *
         * @return 是否成功
         */
        public boolean success() {
            return failure == null;
        }

        /**
         * 获取转换失败错误码。
         *
         * @return 错误码，成功时为null
         */
        public WeaverErrorCode errorCode() {
            return failure == null ? null : failure.getErrorCode();
        }

        /**
         * 获取转换失败提示。
         *
         * @return 错误提示，成功时为null
         */
        public String error() {
            return failure == null ? null : failure.getErrorCode().getMessage();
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
     * 纯转换函数，供资源级预检与JVM回调共用。
     * 不执行插件代码。
     *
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
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORBIDDEN, "禁止转换目标: " + binaryName);
        }
        ClassReader reader;
        try {
            reader = new ClassReader(original);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORMAT_INVALID, "目标类字节码格式不合法: " + binaryName, e);
        }
        if (!reader.getClassName().replace('/', '.').equals(binaryName)) {
            throw new WeaverException(WeaverErrorCode.TARGET_CLASS_MISMATCH, "目标类资源不匹配: " + binaryName);
        }
        ClassWriter writer = new HierarchyClassWriter(reader, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS, hostLoader);
        Set<String> matchedMethods = new HashSet<>();
        Set<String> matched = new HashSet<>();
        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                List<RegisteredPatch> rules = patches.stream()
                        .filter(patch -> {
                            var target = patch.definition().targetMethod();
                            return target.methodName().equals(name) && target.descriptor().equals(descriptor);
                        })
                        .toList();
                if (rules.isEmpty()) {
                    return mv;
                }
                for (RegisteredPatch rule : rules) {
                    matchedMethods.add(rule.getId());
                }
                if ((access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0 || name.equals("<init>") || name.equals("<clinit>")) {
                    throw new WeaverException(WeaverErrorCode.TARGET_METHOD_UNSUPPORTED, "不支持转换该方法: " + binaryName + "#" + name + descriptor);
                }
                return new PatchAdviceAdapter(mv, access, name, descriptor, binaryName, rules, matched);
            }
        };
        reader.accept(visitor, ClassReader.EXPAND_FRAMES);
        validateMatches(patches, matchedMethods, matched);
        try {
            return writer.toByteArray();
        } catch (WeaverException e) {
            throw e;
        } catch (RuntimeException | LinkageError e) {
            throw new WeaverException(WeaverErrorCode.BYTECODE_GENERATION_FAILED, "生成目标类字节码失败: " + binaryName, e);
        }
    }

    /**
     * 校验目标方法及注入位置是否成功匹配。
     *
     * @param patches 转换规则
     * @param matchedMethods 已匹配目标方法的规则ID
     * @param matched 已匹配注入位置的规则ID
     */
    private void validateMatches(List<RegisteredPatch> patches, Set<String> matchedMethods, Set<String> matched) {
        for (RegisteredPatch patch : patches) {
            if (!matchedMethods.contains(patch.getId())) {
                throw new WeaverException(WeaverErrorCode.TARGET_METHOD_NOT_FOUND, "找不到目标方法: " + patch.definition().targetMethod() + "，Patch ID: " + patch.getId());
            }
            if (!matched.contains(patch.getId())) {
                throw new WeaverException(WeaverErrorCode.INJECTION_POINT_NOT_FOUND, "未命中注入位置: " + patch.getId() + " -> " + patch.definition().targetMethod());
            }
        }
    }


    @Override
    public byte[] transform(Module module, ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain domain, byte[] bytes) {
        if (className == null || !owns(loader, domain)) {
            return null;
        }
        String name = className.replace('/', '.');
        if (!isAllowed(name)) {
            return null;
        }
        TransformPlanRegistry.Snapshot snapshot = registry.snapshot();
        List<RegisteredPatch> patches = snapshot.forClass(name);
        // 已加载类恢复原字节码时也要报告成功。
        // 无关的初次加载不记录。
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
            WeaverException failure = e instanceof WeaverException exception ? exception : new WeaverException(WeaverErrorCode.TRANSFORM_FAILED, "转换目标类失败: " + name, e);
            outcomes.put(name, new Outcome(snapshot.generation(), failure));
            logger.log(System.Logger.Level.ERROR, "转换失败: " + name + "，错误码: " + failure.getErrorCode().name(), failure);
            // JVM可能忽略Transformer抛出的异常。
            // Installer必须通过Outcome确认实际转换结果。
            return null;
        }
    }


    public long getTransformedClassCount() {
        return transformedClassCount.get();
    }
}
