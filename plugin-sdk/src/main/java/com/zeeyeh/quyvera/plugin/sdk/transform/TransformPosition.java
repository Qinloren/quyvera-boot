package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 转换位置枚举.
 * @author Qinloren
 * @date 2026/12/29 12:52
 */
public enum TransformPosition {
    /**
     * 方法入口.
     */
    METHOD_ENTRY,

    /**
     * 方法正常返回前.
     */
    METHOD_EXIT,

    /**
     * 指定方法调用前.
     */
    BEFORE_INVOKE,

    /**
     * 指定方法调用后.
     */
    AFTER_INVOKE
}
