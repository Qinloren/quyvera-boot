package com.zeeyeh.quyvera.plugin.weaver.logging;

import com.zeeyeh.quyvera.plugin.sdk.logging.*;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Weaver字节码转换日志发布器。
 * @author Qinloren
 * @date 2026/12/31 17:24
 */
public final class WeaverLogPublisher {

    private final PluginLogSink sink;
    private final AtomicLong failedCount = new AtomicLong();
    private final ThreadLocal<Boolean> publishing =
            new ThreadLocal<>();

    public WeaverLogPublisher(PluginLogSink sink) {
        this.sink = Objects.requireNonNull(sink);
    }

    public void publish(
            PluginLogType type,
            String className,
            long generation,
            long startTime,
            Throwable failure) {
        if (Boolean.TRUE.equals(publishing.get())) {
            failedCount.incrementAndGet();
            return;
        }

        publishing.set(Boolean.TRUE);

        try {
            Map<String, String> metadata = new LinkedHashMap<>();

            metadata.put(
                    "generation",
                    Long.toString(generation));

            if (className != null) {
                metadata.put("targetClass", className);
            }

            if (failure instanceof WeaverException e) {
                metadata.put("errorCode", e.getErrorCode().name());
                metadata.put(
                        "errorMessage",
                        e.getErrorCode().getMessage());
            }

            if (failure != null) {
                metadata.put(
                        "exceptionType",
                        failure.getClass().getName());
            }

            String message = type == PluginLogType.ROLLBACK
                    ? "字节码回滚"
                    : "字节码转换";

            sink.publish(new PluginLogEvent(
                    null,
                    null,
                    PluginLogSource.WEAVER,
                    type,
                    failure == null
                            ? PluginLogLevel.INFO
                            : PluginLogLevel.ERROR,
                    message + (failure == null ? "成功" : "失败"),
                    null,
                    PluginLogContext.getOperatorId(),
                    failure == null,
                    TimeUnit.NANOSECONDS.toMillis(
                            System.nanoTime() - startTime),
                    PluginLogContext.getTraceId(),
                    metadata,
                    OffsetDateTime.now()
            ));
        } catch (RuntimeException | LinkageError e) {
            failedCount.incrementAndGet();
        } finally {
            publishing.remove();
        }
    }

    public long getFailedCount() {
        return failedCount.get();
    }
}