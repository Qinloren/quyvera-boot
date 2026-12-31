package com.zeeyeh.quyvera.plugin.sdk.logging;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 不可变的插件运行日志事件。
 * @param pluginId 插件Id
 * @param pluginVersion 插件版本
 * @param source 日志来源
 * @param type 日志类型
 * @param level 日志级别
 * @param message 日志消息
 * @param stackTrace 异常堆栈
 * @param operatorId 操作者Id
 * @param success 操作是否成功
 * @param duration 操作耗时，单位毫秒
 * @param traceId 链路追踪Id
 * @param metadata 日志元数据
 * @param createTime 日志产生时间
 * @author Qinloren
 * @date 2026/12/31 16:55
 */
public record PluginLogEvent(
        String pluginId,
        String pluginVersion,
        PluginLogSource source,
        PluginLogType type,
        PluginLogLevel level,
        String message,
        String stackTrace,
        Long operatorId,
        Boolean success,
        Long duration,
        String traceId,
        Map<String, String> metadata,
        OffsetDateTime createTime
) {

    public PluginLogEvent {
        Objects.requireNonNull(source, "日志来源不能为空");
        Objects.requireNonNull(type, "日志类型不能为空");
        Objects.requireNonNull(level, "日志级别不能为空");
        Objects.requireNonNull(message, "日志消息不能为空");
        Objects.requireNonNull(createTime, "日志时间不能为空");

        if (message.isBlank()) {
            throw new IllegalArgumentException("日志消息不能为空");
        }

        if (duration != null && duration < 0) {
            throw new IllegalArgumentException("日志耗时不能为负数");
        }

        if (operatorId != null && operatorId <= 0) {
            throw new IllegalArgumentException("操作者Id不合法");
        }

        metadata = metadata == null
                ? Map.of()
                : Map.copyOf(metadata);
    }

    /**
     * 创建普通运行日志事件。
     *
     * @param pluginId 插件Id
     * @param pluginVersion 插件版本
     * @param source 日志来源
     * @param type 日志类型
     * @param level 日志级别
     * @param message 日志消息
     * @return 日志事件
     */
    public static PluginLogEvent message(
            String pluginId,
            String pluginVersion,
            PluginLogSource source,
            PluginLogType type,
            PluginLogLevel level,
            String message) {
        return new PluginLogEvent(
                pluginId,
                pluginVersion,
                source,
                type,
                level,
                message,
                null,
                null,
                null,
                null,
                null,
                Map.of(),
                OffsetDateTime.now()
        );
    }
}