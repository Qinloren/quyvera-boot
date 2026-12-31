package com.zeeyeh.quyvera.plugin;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCreateDto;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import com.zeeyeh.quyvera.plugin.runtime.logging.PluginLogSanitizer;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogEvent;
import com.zeeyeh.quyvera.service.PluginLogService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 插件日志数据库写入适配器。
 * @author Qinloren
 * @date 2026/12/31 18:34
 */
@Component
public class DatabasePluginLogSink {

    private static final int MAX_METADATA_LENGTH = 16384;
    private static final int MAX_METADATA_ENTRIES = 32;

    private final PluginLogService pluginLogService;

    public DatabasePluginLogSink(PluginLogService pluginLogService) {
        this.pluginLogService = pluginLogService;
    }

    /**
     * 批量保存插件运行日志。
     *
     * @param events 日志事件
     */
    public void write(List<PluginLogEvent> events) {
        if (events.isEmpty()) {
            return;
        }
        List<PluginLogCreateDto> logs = new ArrayList<>(events.size());
        for (PluginLogEvent event : events) {
            logs.add(convert(event));
        }
        pluginLogService.createLogs(logs);
    }

    private PluginLogCreateDto convert(PluginLogEvent event) {
        return PluginLogCreateDto.builder()
                .pluginId(sanitizePluginId(event.pluginId()))
                .pluginVersion(clean(event.pluginVersion(), 64))
                .source(PluginLogSource.valueOf(event.source().name()))
                .type(PluginLogType.valueOf(event.type().name()))
                .level(PluginLogLevel.valueOf(event.level().name()))
                .message(PluginLogSanitizer.sanitizeMessage(event.message()))
                .stackTrace(clean(event.stackTrace(), 65536))
                .operatorId(event.operatorId())
                .success(event.success())
                .duration(event.duration())
                .traceId(clean(event.traceId(), 64))
                .metadata(convertMetadata(event.metadata()))
                .createTime(event.createTime())
                .build();
    }

    private JSONObject convertMetadata(Map<String, String> metadata) {
        JSONObject result = new JSONObject();
        int count = 0;
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (count >= MAX_METADATA_ENTRIES) {
                break;
            }
            result.put(clean(entry.getKey(), 128), clean(entry.getValue(), 512));
            count++;
        }
        if (result.toJSONString().length() > MAX_METADATA_LENGTH) {
            JSONObject truncated = new JSONObject();
            truncated.put("metadataTruncated", true);
            return truncated;
        }
        return result;
    }

    private String sanitizePluginId(String pluginId) {
        if (pluginId == null) {
            return null;
        }
        return pluginId.matches("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$") ? pluginId : null;
    }

    private String clean(String value, int maximumLength) {
        if (value == null) {
            return null;
        }
        return PluginLogSanitizer.truncate(value, maximumLength).replace('\0', '\uFFFD');
    }
}