package com.zeeyeh.quyvera.plugin.weaver.transformer;

import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogType;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;
import com.zeeyeh.quyvera.plugin.weaver.injector.PatchAdviceAdapter;
import com.zeeyeh.quyvera.plugin.weaver.logging.WeaverLogPublisher;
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
    private final WeaverLogPublisher logPublisher;

    public QuyveraClassTransformer(TransformPlanRegistry registry, ClassLoader hostLoader) {
        this(registry, hostLoader, null);
    }

    public QuyveraClassTransformer(TransformPlanRegistry registry, ClassLoader hostLoader, URL hostLocation) {
        this(registry, hostLoader, hostLocation, new WeaverLogPublisher(PluginLogSink.noop()));
    }

    public QuyveraClassTransformer(TransformPlanRegistry registry, ClassLoader hostLoader, URL hostLocation, WeaverLogPublisher logPublisher) {
        this.registry = Objects.requireNonNull(registry);
        this.hostLoader = Objects.requireNonNull(hostLoader);
        this.hostLocation = hostLocation;
        this.logPublisher = Objects.requireNonNull(logPublisher);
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


    /**
     * JVM字节码转换回调。
     *
     * @param module 目标类所属模块
     * @param loader 目标类加载器
     * @param className 目标类内部名称
     * @param classBeingRedefined 正在重新转换的类
     * @param domain 目标类保护域
     * @param bytes 原始字节码
     * @return 转换后的字节码，未修改或失败时返回null
     */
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
        // 无关的初次类加载不进行转换，也不记录日志。
        // 已加载类恢复原始字节码时仍然需要记录Outcome。
        if (patches.isEmpty() && classBeingRedefined == null) {
            return null;
        }
        return transformClass(name, bytes, patches, snapshot.generation());
    }

    /**
     * 执行实际转换并记录转换结果。
     */
    private byte[] transformClass(String name, byte[] bytes, List<RegisteredPatch> patches, long generation) {
        long startTime = System.nanoTime();
        byte[] result;
        try {
            result = weave(name, bytes, patches);
        } catch (RuntimeException | LinkageError e) {
            return handleTransformFailure(name, generation, startTime, e);
        }
        if (result != null) {
            transformedClassCount.incrementAndGet();
        }
        outcomes.put(name, new Outcome(generation, null));
        logPublisher.publish(PluginLogType.TRANSFORM, name, generation, startTime, null);
        return result;
    }
    /**
     * 处理字节码转换失败。
     */
    private byte[] handleTransformFailure(String name, long generation, long startTime, Throwable cause) {
        WeaverException failure = cause instanceof WeaverException e ? e : new WeaverException(WeaverErrorCode.TRANSFORM_FAILED, cause);
        outcomes.put(name, new Outcome(generation, failure));
        logPublisher.publish(PluginLogType.TRANSFORM, name, generation, startTime, failure);
        writeFailureLog(name, failure);
        // JVM可能忽略Transformer抛出的异常。
        // Installer必须通过Outcome确认转换是否成功。
        return null;
    }

    /**
     * 输出转换失败的控制台日志。
     */
    private void writeFailureLog(String name, WeaverException failure) {
        try {
            logger.log(System.Logger.Level.ERROR, "转换失败: " + name + "，错误码: " + failure.getErrorCode().name(), failure);
        } catch (RuntimeException | LinkageError ignored) {
            // 控制台日志故障不能影响字节码转换结果。
        }
    }

    public long getTransformedClassCount() {
        return transformedClassCount.get();
    }
}
