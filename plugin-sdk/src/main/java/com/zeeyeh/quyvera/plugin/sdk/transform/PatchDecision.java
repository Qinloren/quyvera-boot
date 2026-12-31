package com.zeeyeh.quyvera.plugin.sdk.transform;

import java.util.Objects;

/**
 * 插件转换处理结果.
 *
 * @author Qinloren
 * @date 2026/12/29 13:00
 */
public record PatchDecision(Action action, Object value) {

    public PatchDecision {
        Objects.requireNonNull(action);
        if (action == Action.CONTINUE && value != null) {
            throw new IllegalArgumentException("CONTINUE动作不能携带返回值");
        }
    }

    /** 转换处理动作. */
    public enum Action {
        /**
         * 继续处理.
         */
        CONTINUE,

        /**
         * 直接返回目标方法.
         */
        RETURN_METHOD,

        /**
         * 跳过当前指定的方法调用.
         */
        SKIP_INVOCATION;
    }

    private static final PatchDecision CONTINUE = new PatchDecision(Action.CONTINUE, null);

    /**
     * 继续处理.
     */
    public static PatchDecision continueExecution() {
        return CONTINUE;
    }

    /**
     * 直接返回目标方法.
     *
     * @param value 返回值
     */
    public static PatchDecision returnMethod(Object value) {
        return new PatchDecision(Action.RETURN_METHOD, value);
    }

    /**
     * 直接返回目标方法.
     */
    public static PatchDecision returnVoid() {
        return new PatchDecision(Action.RETURN_METHOD, null);
    }

    /**
     * 直接返回目标方法.
     *
     * @param value 替代调用结果
     */
    public static PatchDecision skipInvocation(Object value) {
        return new PatchDecision(Action.SKIP_INVOCATION, value);
    }

    /**
     * 直接返回目标方法.
     */
    public static PatchDecision skipInvocationVoid() {
        return new PatchDecision(Action.SKIP_INVOCATION, null);
    }
}
