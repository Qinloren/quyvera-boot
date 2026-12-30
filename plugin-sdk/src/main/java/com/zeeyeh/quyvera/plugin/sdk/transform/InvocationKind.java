package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * JVM方法调用类型.
 * @author Qinloren
 * @date 2026/12/29 12:56
 */
public enum InvocationKind {

    /**
     * 非静态方法调用.
     */
    VIRTUAL,
    /**
     * 静态方法调用.
     */
    STATIC,
    /**
     * 接口方法调用.
     */
    INTERFACE,
    /**
     * 特殊方法调用.
     */
    SPECIAL,
    /**
     * 任意方法调用.
     */
    ANY
}
