package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 方法调用指令选择器.
 *
 * @param ownerClassName 被调用方法所属类
 * @param methodName     被调用方法名称
 * @param descriptor    被调用方法描述符
 * @param kind           方法调用类型
 * @author Qinloren
 * @date 2026/12/29 12:58
 */
public record InvocationSelector(String ownerClassName, String methodName, String descriptor, InvocationKind kind) {

    public InvocationSelector {
        if (ownerClassName == null || ownerClassName.isBlank()) {
            throw new IllegalArgumentException("ownerClassName不能为空");
        }
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("methodName不能为空");
        }
        if (descriptor == null || descriptor.isBlank()) {
            throw new IllegalArgumentException("descriptor不能为空");
        }
        kind = kind == null ? InvocationKind.ANY : kind;
    }
}
