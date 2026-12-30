package com.zeeyeh.quyvera.plugin.weaver.injector;

import com.zeeyeh.quyvera.plugin.sdk.transform.InvocationKind;
import com.zeeyeh.quyvera.plugin.sdk.transform.InvocationSelector;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;
import com.zeeyeh.quyvera.plugin.sdk.transform.TransformPosition;
import com.zeeyeh.quyvera.plugin.weaver.registry.RegisteredPatch;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.AdviceAdapter;
import org.objectweb.asm.commons.Method;

import java.util.List;
import java.util.Set;

/**
 * Quyvera统一方法字节码注入器.
 * 支持：
 * METHOD_ENTRY
 * METHOD_EXIT
 * BEFORE_INVOKE
 * AFTER_INVOKE
 * @author Qinloren
 * @date 2026/12/29 14:03
 */
public final class PatchAdviceAdapter extends AdviceAdapter {

    private static final Type OBJECT = Type.getType(Object.class);
    private static final Type OBJECT_ARRAY = Type.getType(Object[].class);
    private static final Type DECISION = Type.getObjectType("com/zeeyeh/quyvera/plugin/sdk/transform/PatchDecision");
    private static final Type ACTION =
        Type.getObjectType("com/zeeyeh/quyvera/plugin/sdk/transform/PatchDecision$Action");
    private static final Type BRIDGE = Type.getObjectType("com/zeeyeh/quyvera/plugin/runtime/bridge/PatchBridge");
    private static final String BRIDGE_DESCRIPTOR =
        "(Ljava/lang/String;"
        + "Ljava/lang/String;"
        + "Ljava/lang/Object;"
        + "[Ljava/lang/Object;"
        + "Ljava/lang/String;"
        + "Ljava/lang/String;"
        + "Ljava/lang/String;"
        + "I"
        + "Ljava/lang/String;"
        + "Ljava/lang/String;"
        + "Ljava/lang/String;"
        + "I"
        + "Ljava/lang/Object;"
        + "[Ljava/lang/Object;"
        + "[Ljava/lang/Object;"
        + ")Lcom/zeeyeh/quyvera/plugin/sdk/transform/PatchDecision;";
    private static final Method BRIDGE_DISPATCH = new Method("dispatch", BRIDGE_DESCRIPTOR);
    private static final Method ACTION_ACCESSOR = new Method("action",
        "()Lcom/zeeyeh/quyvera/plugin/sdk/transform/PatchDecision$Action;");
    private static final Method VALUE_ACCESSOR = new Method("value", "()Ljava/lang/Object;");
    private final String className;
    private final String currentMethodName;
    private final String currentMethodDescriptor;
    private final boolean staticMethod;
    private final Type[] methodArguments;
    private final Type methodReturnType;

    private final List<RegisteredPatch> patches;
    private final Set<String> matchedPatches;
    private int targetArgumentsLocal;
    private int targetReceiverLocal = -1;

    /**
     * 防止注入指令再次被自身拦截.
     */
    private boolean injecting;

    public PatchAdviceAdapter(
        MethodVisitor methodVisitor,
        int access,
        String methodName,
        String methodDescriptor,
        String className,
        List<RegisteredPatch> patches, Set<String> matchedPatches
    ) {
        super(Opcodes.ASM9, methodVisitor, access, methodName, methodDescriptor);
        this.className = className;
        this.currentMethodName = methodName;
        this.currentMethodDescriptor = methodDescriptor;
        this.staticMethod = (access & Opcodes.ACC_STATIC) != 0;
        this.methodArguments = Type.getArgumentTypes(methodDescriptor);
        this.methodReturnType = Type.getReturnType(methodDescriptor);
        this.patches = patches;
        this.matchedPatches = matchedPatches;
    }

    /**
     * 方法入口.
     */
    @Override
    protected void onMethodEnter() {
        injecting = true;
        try {
            // 参数槽在原方法中可能被复用；入口捕获一次，后续只读取快照。
            if (!staticMethod) {
                targetReceiverLocal = newLocal(OBJECT);
                loadThis();
                storeLocal(targetReceiverLocal, OBJECT);
            }
            targetArgumentsLocal = createTargetArguments();
            for (RegisteredPatch patch : patches) {
                if (patch.definition().position() != TransformPosition.METHOD_ENTRY) {
                    continue;
                }
                int decision = dispatch(patch, TransformPosition.METHOD_ENTRY,
                    null, null, null, -1, -1, -1, -1);
                syncTargetArguments(targetArgumentsLocal);
                Label continueLabel = new Label();
                loadDecisionAction(decision, "RETURN_METHOD", continueLabel);
                if (methodReturnType.getSort() != Type.VOID) {
                    loadLocal(decision);
                    invokeVirtual(DECISION, VALUE_ACCESSOR);
                    castOrUnbox(methodReturnType);
                }
                // 直接发出返回指令，不触发 METHOD_EXIT。提前返回的约定。
                returnValue();
                mark(continueLabel);
            }
        } finally {
            injecting = false;
        }
    }

    /**
     * 方法正常退出.
     */
    @Override
    protected void onMethodExit(int opcode) {
        // 不处理异常退出
        if (opcode == Opcodes.ATHROW) {
            return;
        }
        List<RegisteredPatch> exitPatches = patches.stream()
            .filter(patch -> patch.definition().position() == TransformPosition.METHOD_EXIT)
            .toList();
        if (exitPatches.isEmpty()) {
            return;
        }
        injecting = true;
        int returnLocal = -1;
        // 暂存原始返回值
        if (methodReturnType.getSort() != Type.VOID) {
            returnLocal = newLocal(methodReturnType);
            storeLocal(returnLocal, methodReturnType);
        }
        int resultHolder = createResultHolder(methodReturnType, returnLocal);
        for (RegisteredPatch patch : exitPatches) {

            dispatch(patch, TransformPosition.METHOD_EXIT, null, null, null, -1, -1, -1, resultHolder);
            // 取出插件修改后的返回值
            if (methodReturnType.getSort() != Type.VOID) {
                loadLocal(resultHolder);
                push(0);
                arrayLoad(OBJECT);
                castOrUnbox(methodReturnType);
                storeLocal(returnLocal, methodReturnType);
            }
        }
        if (methodReturnType.getSort() != Type.VOID) {
            loadLocal(returnLocal);
        }
        injecting = false;
    }

    /**
     * 方法内部调用指令.
     */
    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor,
        boolean isInterface) {
        if (injecting || "<init>".equals(name)) {
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
            return;
        }
        InvocationKind kind = getInvocationKind(opcode);
        List<RegisteredPatch> beforePatches = getInvocationPatches(TransformPosition.BEFORE_INVOKE, owner, name,
            descriptor, kind);
        List<RegisteredPatch> afterPatches = getInvocationPatches(TransformPosition.AFTER_INVOKE, owner, name,
            descriptor, kind);
        if (beforePatches.isEmpty() && afterPatches.isEmpty()) {
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
            return;
        }
        injecting = true;
        try {
            CallSite site = captureCall(opcode, owner, name, descriptor, kind);
            Label end = new Label();
            emitBefore(site, beforePatches, end);
            loadCall(site);
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
            emitAfter(site, afterPatches);
            mark(end);
        } finally {
            injecting = false;
        }
    }

    private CallSite captureCall(int opcode, String owner, String name, String descriptor, InvocationKind kind) {
        Type[] arguments = Type.getArgumentTypes(descriptor);
        int[] locals = new int[arguments.length];
        for (int i = arguments.length - 1; i >= 0; i--) {
            locals[i] = newLocal(arguments[i]);
            storeLocal(locals[i], arguments[i]);
        }
        int receiver = -1;
        if (opcode != Opcodes.INVOKESTATIC) {
            Type receiverType = Type.getObjectType(owner);
            receiver = newLocal(receiverType);
            storeLocal(receiver, receiverType);
        }
        return new CallSite(owner, name, descriptor, kind, arguments, Type.getReturnType(descriptor),
            locals, receiver, createInvocationArguments(arguments, locals));
    }

    private void emitBefore(CallSite site, List<RegisteredPatch> rules, Label end) {
        for (RegisteredPatch patch : rules) {
            int decision = dispatchCall(patch, TransformPosition.BEFORE_INVOKE, site, -1);
            Label proceed = new Label();
            loadDecisionAction(decision, "SKIP_INVOCATION", proceed);
            if (site.returnType().getSort() != Type.VOID) {
                loadLocal(decision);
                invokeVirtual(DECISION, VALUE_ACCESSOR);
                castOrUnbox(site.returnType());
            }
            goTo(end);
            mark(proceed);
            syncInvocationArguments(site.argumentsLocal(), site.argumentTypes(), site.locals());
        }
    }

    private void loadCall(CallSite site) {
        if (site.receiverLocal() >= 0) {
            loadLocal(site.receiverLocal());
        }
        for (int i = 0; i < site.argumentTypes().length; i++) {
            loadLocal(site.locals()[i], site.argumentTypes()[i]);
        }
    }

    private void emitAfter(CallSite site, List<RegisteredPatch> rules) {
        if (rules.isEmpty()) {
            return;
        }
        Type type = site.returnType();
        int resultLocal = -1;
        if (type.getSort() != Type.VOID) {
            resultLocal = newLocal(type);
            storeLocal(resultLocal, type);
        }
        int holder = createResultHolder(type, resultLocal);
        for (RegisteredPatch patch : rules) {
            dispatchCall(patch, TransformPosition.AFTER_INVOKE, site, holder);
        }
        if (type.getSort() != Type.VOID) {
            loadLocal(holder);
            push(0);
            arrayLoad(OBJECT);
            castOrUnbox(type);
        }
    }

    private int dispatchCall(RegisteredPatch patch, TransformPosition position, CallSite site, int holder) {
        return dispatch(patch, position, site.owner(), site.name(), site.descriptor(), site.kind().ordinal(),
            site.receiverLocal(), site.argumentsLocal(), holder);
    }

    /** 单个调用点的局部变量和类型信息. */
    private record CallSite(String owner, String name, String descriptor, InvocationKind kind,
        Type[] argumentTypes, Type returnType, int[] locals, int receiverLocal, int argumentsLocal) {
    }

    /**
     * 调用PatchBridge.
     */
    private int dispatch(RegisteredPatch patch, TransformPosition position, String invocationOwner,
        String invocationName, String invocationDescriptor, int invocationKind, int receiverLocal,
        int invocationArgumentsLocal, int resultHolderLocal) {
        matchedPatches.add(patch.getId());
        push(patch.activationId());
        push(patch.definition().id());
        if (staticMethod) {
            pushNull();
        } else {
            loadLocal(targetReceiverLocal, OBJECT);
        }
        loadLocal(targetArgumentsLocal);
        push(className);
        push(currentMethodName);
        push(currentMethodDescriptor);
        push(position.ordinal());
        if (invocationOwner == null) {
            pushNull();
            pushNull();
            pushNull();
        } else {
            push(invocationOwner.replace('/', '.'));
            push(invocationName);
            push(invocationDescriptor);
        }
        push(invocationKind);
        if (receiverLocal < 0) {
            pushNull();
        } else {
            loadLocal(receiverLocal);
        }
        if (invocationArgumentsLocal < 0) {
            pushNull();
        } else {
            loadLocal(invocationArgumentsLocal);
        }
        if (resultHolderLocal < 0) {
            pushNull();
        } else {
            loadLocal(resultHolderLocal);
        }
        invokeStatic(BRIDGE, BRIDGE_DISPATCH);
        int decisionLocal = newLocal(DECISION);
        storeLocal(decisionLocal);
        return decisionLocal;
    }

    /**
     * 创建目标方法参数数组.
     */
    private int createTargetArguments() {
        push(methodArguments.length);
        newArray(OBJECT);
        int local = newLocal(OBJECT_ARRAY);
        storeLocal(local);
        for (int i = 0; i < methodArguments.length; i++) {
            loadLocal(local);
            push(i);
            loadArg(i);
            box(methodArguments[i]);
            arrayStore(OBJECT);
        }
        return local;
    }

    /**
     * 同步目标方法参数.
     */
    private void syncTargetArguments(int arrayLocal) {
        for (int i = 0; i < methodArguments.length; i++) {
            loadLocal(arrayLocal);
            push(i);
            arrayLoad(OBJECT);
            castOrUnbox(methodArguments[i]);
            storeArg(i);
        }
    }

    /**
     * 创建方法调用参数数组.
     */
    private int createInvocationArguments(Type[] types, int[] locals) {
        push(types.length);
        newArray(OBJECT);
        int arrayLocal = newLocal(OBJECT_ARRAY);
        storeLocal(arrayLocal);
        for (int i = 0; i < types.length; i++) {
            loadLocal(arrayLocal);
            push(i);
            loadLocal(locals[i], types[i]);
            box(types[i]);
            arrayStore(OBJECT);
        }
        return arrayLocal;
    }

    /**
     * 同步方法调用参数.
     */
    private void syncInvocationArguments(int arrayLocal, Type[] types, int[] locals) {
        for (int i = 0; i < types.length; i++) {
            loadLocal(arrayLocal);
            push(i);
            arrayLoad(OBJECT);
            castOrUnbox(types[i]);
            storeLocal(locals[i], types[i]);
        }
    }

    /**
     * 创建返回值容器.
     */
    private int createResultHolder(
        Type type,
        int valueLocal
    ) {
        push(1);
        newArray(OBJECT);
        int holder = newLocal(OBJECT_ARRAY);
        storeLocal(holder);
        loadLocal(holder);
        push(0);
        if (type.getSort() == Type.VOID) {
            pushNull();
        } else {
            loadLocal(valueLocal, type);
            box(type);
        }
        arrayStore(OBJECT);
        return holder;
    }

    /**
     * 判断PatchDecision动作.
     */
    private void loadDecisionAction(int decisionLocal, String actionName, Label continueLabel) {
        loadLocal(decisionLocal);
        invokeVirtual(DECISION, ACTION_ACCESSOR);
        getStatic(ACTION, actionName, ACTION);
        ifCmp(ACTION, NE, continueLabel);
    }

    /** 发出null常量. */
    private void pushNull() {
        mv.visitInsn(Opcodes.ACONST_NULL);
    }

    /** Object转换为目标类型. */
    private void castOrUnbox(Type type) {
        if (type.getSort() == Type.OBJECT
            || type.getSort() == Type.ARRAY) {
            checkCast(type);
        } else if (type.getSort() != Type.VOID) {
            unbox(type);
        }
    }

    /**
     * 获取方法调用类型.
     */
    private InvocationKind getInvocationKind(int opcode) {
        return switch (opcode) {
            case Opcodes.INVOKEVIRTUAL -> InvocationKind.VIRTUAL;
            case Opcodes.INVOKESTATIC -> InvocationKind.STATIC;
            case Opcodes.INVOKEINTERFACE -> InvocationKind.INTERFACE;
            case Opcodes.INVOKESPECIAL -> InvocationKind.SPECIAL;
            default -> InvocationKind.ANY;
        };
    }

    /**
     * 获取匹配的方法调用转换规则.
     */
    private List<RegisteredPatch> getInvocationPatches(TransformPosition position, String owner, String name,
        String descriptor, InvocationKind kind) {
        return patches.stream()
            .filter(patch -> {
            PatchDefinition definition = patch.definition();
            if (definition.position() != position) {
                return false;
            }
            InvocationSelector selector = definition.invocationSelector();
            if (selector == null) {
                return false;
            }
            return selector.ownerClassName()
                .replace('.', '/')
                .equals(owner)
            && selector.methodName().equals(name)
            && selector.descriptor().equals(descriptor)
            && (selector.kind() == InvocationKind.ANY
                || selector.kind() == kind);
        })
            .toList();
    }
}
