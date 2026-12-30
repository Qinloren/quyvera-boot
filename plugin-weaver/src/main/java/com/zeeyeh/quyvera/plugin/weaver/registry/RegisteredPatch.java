package com.zeeyeh.quyvera.plugin.weaver.registry;

import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;

import java.util.Objects;

/**
 * 已注册的转换规则；activationId 每次启用都不同.
 * @param pluginId 插件ID
 * @param activationId 激活ID
 * @param definition 转换规则定义
 */
public record RegisteredPatch(String pluginId, String activationId, PatchDefinition definition) {
    public RegisteredPatch {
        Objects.requireNonNull(pluginId);
        Objects.requireNonNull(activationId);
        Objects.requireNonNull(definition);
        if (pluginId.isBlank() || pluginId.contains(":") || activationId.isBlank()) {
            throw new IllegalArgumentException("非法插件ID或激活ID");
        }
    }

    public String getId() {
        return pluginId + ":" + definition.id();
    }
}
