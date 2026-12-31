package com.zeeyeh.quyvera.plugin.logging;

import com.zeeyeh.quyvera.plugin.runtime.logging.PluginLogSanitizer;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 插件日志事件规范化工具。
 * 在日志进入异步队列之前限制字段大小。
 * @author Qinloren
 * @date 2026/12/31 21:07
 */
public final class PluginLogEventNormalizer {

    private static final int MAX_PLUGIN_ID_LENGTH = 128;
    private static final int MAX_PLUGIN_VERSION_LENGTH = 64;
    private static final int MAX_STACK_TRACE_LENGTH = 65536;
    private static final int MAX_TRACE_ID_LENGTH = 64;
    private static final int MAX_METADATA_ENTRIES = 32;
    private static final int MAX_METADATA_KEY_LENGTH = 128;
    private static final int MAX_METADATA_VALUE_LENGTH = 512;

    private static final Pattern PLUGIN_ID_PATTERN =
            Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$");

    private PluginLogEventNormalizer() {
    }

    /**
     * 规范化插件日志事件。
     *
     * @param event 原始日志事件
     * @return 规范化后的日志事件
     */
    public static PluginLogEvent normalize(PluginLogEvent event) {
        Objects.requireNonNull(event, "日志事件不能为空");
        String message = PluginLogSanitizer.sanitizeMessage(event.message());
        if (message == null || message.isBlank()) {
            message = "插件日志消息为空";
        }
        return new PluginLogEvent(
                normalizePluginId(event.pluginId()),
                clean(event.pluginVersion(), MAX_PLUGIN_VERSION_LENGTH),
                event.source(),
                event.type(),
                event.level(),
                message,
                clean(event.stackTrace(), MAX_STACK_TRACE_LENGTH),
                event.operatorId(),
                event.success(),
                event.duration(),
                clean(event.traceId(), MAX_TRACE_ID_LENGTH),
                normalizeMetadata(event.metadata()),
                event.createTime()
        );
    }

    /**
     * 规范化插件Id。
     *
     * @param pluginId 插件Id
     * @return 合法的插件Id，不合法时返回null
     */
    private static String normalizePluginId(String pluginId) {
        if (pluginId == null || pluginId.length() > MAX_PLUGIN_ID_LENGTH) {
            return null;
        }
        return PLUGIN_ID_PATTERN.matcher(pluginId).matches() ? pluginId : null;
    }

    /**
     * 规范化日志元数据。
     *
     * @param metadata 原始元数据
     * @return 规范化后的元数据
     */
    private static Map<String, String> normalizeMetadata(Map<String, String> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return Map.of();
        }
        Map<String, String> result = new LinkedHashMap<>();
        int count = 0;
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (count >= MAX_METADATA_ENTRIES) {
                break;
            }
            count++;
            String key = clean(entry.getKey(), MAX_METADATA_KEY_LENGTH);
            String value = clean(entry.getValue(), MAX_METADATA_VALUE_LENGTH);
            if (key == null || key.isBlank() || value == null) {
                continue;
            }
            result.putIfAbsent(key, value);
        }
        return Map.copyOf(result);
    }

    /**
     * 清理字符串中的非法字符并限制长度。
     *
     * @param value 原始字符串
     * @param maximumLength 最大长度
     * @return 清理后的字符串
     */
    private static String clean(String value, int maximumLength) {
        if (value == null) {
            return null;
        }
        return PluginLogSanitizer.truncate(value, maximumLength).replace('\0', '\uFFFD');
    }
}