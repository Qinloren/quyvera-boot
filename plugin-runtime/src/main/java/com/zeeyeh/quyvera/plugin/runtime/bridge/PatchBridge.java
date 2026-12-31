package com.zeeyeh.quyvera.plugin.runtime.bridge;

import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginContext;
import com.zeeyeh.quyvera.plugin.sdk.transform.*;

import java.lang.invoke.MethodType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 宿主字节码只调用此类。第一参数是每次激活唯一的token，非永久pluginId.
 * 老调用栈不能误调用同一个ID重新启用后的新插件实例。
 * @author Qinloren
 * @date 2026/12/30 13:09
 */
public final class PatchBridge {
    private record Activation(PluginContext context, CallbackGate gate, ClassLoader hostLoader, Map<String, PatchHandler> handlers) {
    }

    private record PatchIdentity(String activationId, String patchId) {
    }

    private static final ThreadLocal<Set<PatchIdentity>> ACTIVE_PATCHES = ThreadLocal.withInitial(HashSet::new);

    private static final Map<String, Activation> ACTIVATIONS = new ConcurrentHashMap<>();
    private PatchBridge() {
    }

    public static void registerActivation(String token, PluginContext context, CallbackGate gate,
        ClassLoader hostLoader, List<PatchDefinition> patches) {
        Map<String, PatchHandler> handlers = new HashMap<>();
        for (var p : patches) {
            if (handlers.putIfAbsent(p.id(), p.handler()) != null) {
                throw new IllegalArgumentException("重复Patch: " + p.id());
            }
        }
        if (ACTIVATIONS.putIfAbsent(token, new Activation(context, gate, hostLoader, Map.copyOf(handlers))) != null) {
            throw new IllegalStateException("重复激活token");
        }
    }

    public static void unregisterActivation(String token) {
        ACTIVATIONS.remove(token);
    }

    /** 与PatchAdviceAdapter中的BRIDGE_DESCRIPTOR严格对应. */
    public static PatchDecision dispatch(String activationId, String patchId, Object target, Object[] targetArguments,
        String targetClassName, String targetMethodName, String targetMethodDescriptor,
        int position, String invocationOwner, String invocationMethodName,
        String invocationDescriptor, int invocationKind, Object receiver,
        Object[] invocationArguments, Object[] resultHolder) {
        Activation activation = ACTIVATIONS.get(activationId);
        if (activation == null) {
            return PatchDecision.continueExecution();
        }
        PatchHandler handler = activation.handlers().get(patchId);
        if (handler == null) {
            return PatchDecision.continueExecution();
        }
        var lease = activation.gate().enter();
        if (lease == null) {
            return PatchDecision.continueExecution();
        }
        PatchIdentity identity = new PatchIdentity(activationId, patchId);
        Set<PatchIdentity> activePatches = ACTIVE_PATCHES.get();

        if (!activePatches.add(identity)) {
            lease.close();
            return PatchDecision.continueExecution();
        }
        try (lease) {
            TransformPosition where = TransformPosition.values()[position];
            MethodType targetType = MethodType.fromMethodDescriptorString(targetMethodDescriptor,
                activation.hostLoader());
            MethodType callType = invocationDescriptor == null ? null
                : MethodType.fromMethodDescriptorString(invocationDescriptor, activation.hostLoader());
            // 写入副本；处理器成功且返回合法Decision后才提交数组变更。
            Object[] args = targetArguments.clone();
            Object[] callArgs = invocationArguments == null ? null : invocationArguments.clone();
            Object[] result = resultHolder == null ? null : resultHolder.clone();
            Site site = callType == null ? null : new Site(invocationOwner, invocationMethodName, invocationDescriptor,
                receiver, callArgs, result, callType, where);
            Invocation invocation = new Invocation(activation.context(), new TargetMethod(targetClassName,
                targetMethodName, targetMethodDescriptor),
                target, args, result, targetType, where, site);
            PatchDecision decision = Objects.requireNonNull(handler.handle(invocation), "PatchDecision不能为空");
            validateDecision(where, decision, targetType, callType);
            if (where == TransformPosition.METHOD_ENTRY) {
                System.arraycopy(args, 0, targetArguments, 0, args.length);
            }
            if (where == TransformPosition.BEFORE_INVOKE) {
                System.arraycopy(callArgs, 0, invocationArguments, 0, callArgs.length);
            }
            if (result != null) {
                resultHolder[0] = result[0];
            }
            return decision;
        } catch (Exception e) {
            throw new IllegalStateException("Patch执行失败: " + activation.context().getPluginId() + ":" + patchId, e);
        } finally {
            activePatches.remove(identity);

            if (activePatches.isEmpty()) {
                ACTIVE_PATCHES.remove();
            }
        }
    }

    private static void validateDecision(TransformPosition where, PatchDecision decision, MethodType target,
        MethodType called) {
        switch (decision.action()) {
            case CONTINUE -> {
            }
            case RETURN_METHOD -> {
                if (where != TransformPosition.METHOD_ENTRY) {
                    throw new IllegalStateException("只有METHOD_ENTRY允许提前返回");
                }
                validateValue(target.returnType(), decision.value());
            }
            case SKIP_INVOCATION -> {
                if (where != TransformPosition.BEFORE_INVOKE || called == null) {
                    throw new IllegalStateException("只有BEFORE_INVOKE允许跳过调用");
                }
                validateValue(called.returnType(), decision.value());
            }
        }
    }

    private static void validateValue(Class<?> expected, Object value) {
        if (expected == void.class) {
            if (value != null) {
                throw new IllegalArgumentException("void不能有返回值");
            }
            return;
        }
        if (expected.isPrimitive()) {
            Class<?> wrapper = primitiveWrapper(expected);
            if (!wrapper.isInstance(value)) {
                throw new IllegalArgumentException("需要非空 " + wrapper.getSimpleName());
            }
        } else if (value != null && !expected.isInstance(value)) {
            throw new IllegalArgumentException("值不符合目标类型: " + expected.getName());
        }
    }

    private static Class<?> primitiveWrapper(Class<?> expected) {
        return switch (expected.getName()) {
            case "boolean" -> Boolean.class;
            case "byte" -> Byte.class;
            case "char" -> Character.class;
            case "short" -> Short.class;
            case "int" -> Integer.class;
            case "long" -> Long.class;
            case "float" -> Float.class;
            case "double" -> Double.class;
            default -> throw new IllegalArgumentException("不支持类型: " + expected);
        };
    }

    private record Invocation(PluginContext context, TargetMethod targetMethod, Object target, Object[] arguments,
        Object[] result, MethodType type, TransformPosition where, Site site) implements PatchInvocation {
        @Override
        public String getPluginId() {
            return context.getPluginId();
        }

        @Override
        public PluginContext getPluginContext() {
            return context;
        }

        @Override
        public TargetMethod getTargetMethod() {
            return targetMethod;
        }

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public int getArgumentCount() {
            return arguments.length;
        }

        @Override
        public Object getArgument(int index) {
            return arguments[index];
        }

        @Override
        public void setArgument(int index, Object value) {
            if (where != TransformPosition.METHOD_ENTRY) {
                throw new IllegalStateException("只能在METHOD_ENTRY修改目标方法参数");
            }
            validateValue(type.parameterType(index), value);
            arguments[index] = value;
        }
        private void requireExit() {
            if (where != TransformPosition.METHOD_EXIT || result == null) {
                throw new IllegalStateException("只在METHOD_EXIT提供返回值");
            }
        }

        @Override
        public Object getReturnValue() {
            requireExit();
            return result[0];
        }

        @Override
        public void setReturnValue(Object value) {
            requireExit();
            validateValue(type.returnType(), value);
            result[0] = value;
        }

        @Override
        public Optional<PatchInvocationSite> getInvocationSite() {
            return Optional.ofNullable(site);
        }
    }

    private record Site(String owner, String name, String descriptor, Object receiver, Object[] arguments,
        Object[] result, MethodType type, TransformPosition where) implements PatchInvocationSite {
        @Override
        public String getOwnerClassName() {
            return owner;
        }

        @Override
        public String getMethodName() {
            return name;
        }

        @Override
        public String getDescriptor() {
            return descriptor;
        }

        @Override
        public Object getReceiver() {
            return receiver;
        }

        @Override
        public int getArgumentCount() {
            return arguments.length;
        }

        @Override
        public Object getArgument(int index) {
            return arguments[index];
        }

        @Override
        public void setArgument(int index, Object value) {
            if (where != TransformPosition.BEFORE_INVOKE) {
                throw new IllegalStateException("只能在BEFORE_INVOKE修改调用参数");
            }
            validateValue(type.parameterType(index), value);
            arguments[index] = value;
        }
        private void requireAfter() {
            if (where != TransformPosition.AFTER_INVOKE || result == null) {
                throw new IllegalStateException("只在AFTER_INVOKE提供调用结果");
            }
        }

        @Override
        public Object getResult() {
            requireAfter();
            return result[0];
        }

        @Override
        public void setResult(Object value) {
            requireAfter();
            validateValue(type.returnType(), value);
            result[0] = value;
        }
    }
}
