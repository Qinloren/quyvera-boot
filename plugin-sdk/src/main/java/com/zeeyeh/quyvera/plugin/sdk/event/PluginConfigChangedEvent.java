package com.zeeyeh.quyvera.plugin.sdk.event;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * 插件生效配置变更事件。
 * @param pluginId 插件ID
 * @param changeType 配置变更类型
 * @param createTime 事件创建时间
 * @author Qinloren
 * @date 2026/12/31 19:17
 */
public record PluginConfigChangedEvent(String pluginId, ChangeType changeType, OffsetDateTime createTime) implements PluginEvent {

    public PluginConfigChangedEvent {
        Objects.requireNonNull(pluginId);
        Objects.requireNonNull(changeType);
        Objects.requireNonNull(createTime);
    }

    /**
     * 配置变更类型。
     */
    public enum ChangeType {
        UPDATE,
        REPLACE,
        RESET,
        RELOAD
    }
}