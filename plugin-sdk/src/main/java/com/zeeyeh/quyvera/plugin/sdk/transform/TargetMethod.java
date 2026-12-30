package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 目标方法描述.
 *
 * @param className  目标类全限定名
 * @param methodName 方法名称
 * @param descriptor JVM方法描述符
 * @author Qinloren
 * @date 2026/12/29 12:54
 */
public record TargetMethod(String className, String methodName, String descriptor) {

    public TargetMethod {
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException("className不能为空");
        }
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("methodName不能为空");
        }
        if (descriptor == null || descriptor.isBlank()) {
            throw new IllegalArgumentException("descriptor不能为空");
        }
    }
}
