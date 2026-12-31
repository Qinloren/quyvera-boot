package com.zeeyeh.quyvera.plugin.runtime.logging;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.logging.*;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Runtime结构化日志记录器。
 * @author Qinloren
 * @date 2026/12/31 17:07
 */
public final class RuntimePluginLogger {

    private final SafePluginLogPublisher publisher;

    public RuntimePluginLogger(SafePluginLogPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher);
    }

    public void success(PluginMeta meta, PluginLogType type, String message, long startTime) {
        publish(meta, type, message, startTime, null);
    }

    public void failure(PluginMeta meta, PluginLogType type, String message, long startTime, Throwable failure) {
        publish(meta, type, message, startTime, failure);
    }

    public void publish(PluginMeta meta, PluginLogType type, String message, long startTime, Throwable failure) {
        publisher.publish(() -> new PluginLogEvent(
                meta == null ? null : meta.id(),
                meta == null ? null : meta.version(),
                PluginLogSource.RUNTIME,
                type,
                failure == null ? PluginLogLevel.INFO : PluginLogLevel.ERROR,
                PluginLogSanitizer.sanitizeMessage(message),
                PluginLogSanitizer.sanitizeStackTrace(failure),
                PluginLogContext.getOperatorId(),
                failure == null,
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime),
                PluginLogContext.getTraceId(),
                describeFailure(failure),
                OffsetDateTime.now()
        ));
    }

    private Map<String, String> describeFailure(Throwable failure) {
        if (failure == null) {
            return Map.of();
        }
        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put("exceptionType", failure.getClass().getName());
        switch (failure) {
            case PluginRuntimeException e -> {
                metadata.put("errorSource", "RUNTIME");
                metadata.put("errorCode", e.getErrorCode().name());
                metadata.put("errorMessage", e.getErrorCode().getMessage());
            }
            case WeaverException e -> {
                metadata.put("errorSource", "WEAVER");
                metadata.put("errorCode", e.getErrorCode().name());
                metadata.put("errorMessage", e.getErrorCode().getMessage());
            }
            case QypPackageException e -> {
                metadata.put("errorSource", "QYP");
                metadata.put("errorCode", e.getCode().name());
                metadata.put("errorMessage", e.getCode().getMessage());
            }
            default -> metadata.put("errorMessage", "插件运行过程中发生异常");
        }
        return metadata;
    }
}