package com.zeeyeh.quyvera.plugin.sdk.transform;

import java.util.Objects;

/**
 * 插件字节码转换定义.
 *
 * @param id                 转换规则唯一标识（插件内部唯一）
 * @param targetMethod       目标方法
 * @param position           转换位置
 * @param invocationSelector 方法调用选择器
 * @param priority           转换优先级，数字越小越先执行
 * @param handler            插件处理器
 * @author Qinloren
 * @date 2026/12/29 13:09
 */
public record PatchDefinition(String id, TargetMethod targetMethod, TransformPosition position,
    InvocationSelector invocationSelector, int priority, PatchHandler handler) {

    public PatchDefinition {
        if (id == null || id.isBlank() || id.contains(":")) {
            throw new IllegalArgumentException("非法Patch ID");
        }
        Objects.requireNonNull(targetMethod);
        Objects.requireNonNull(position);
        Objects.requireNonNull(handler);
        boolean invocation = position == TransformPosition.BEFORE_INVOKE
        || position == TransformPosition.AFTER_INVOKE;
        if (invocation != (invocationSelector != null)) {
            throw new IllegalArgumentException("调用选择器与注入位置不匹配");
        }
    }

}

