package com.zeeyeh.quyvera.plugin.runtime.logging;

import com.zeeyeh.quyvera.plugin.sdk.logging.*;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 使用JDK System.Logger的插件日志实现.
 * @author Qinloren
 * @date 2026/12/30 13:13
 */
public final class DefaultPluginLogger implements PluginLogger {

    private final String pluginId;
    private final String pluginVersion;
    private final System.Logger logger;
    private final SafePluginLogPublisher publisher;

    /**
     * 创建仅输出控制台日志的插件日志实例。
     * @param pluginId 插件Id
     */
    public DefaultPluginLogger(String pluginId) {
        this(pluginId, null, new SafePluginLogPublisher(PluginLogSink.noop()));
    }

    /**
     * 创建支持结构化日志发布的插件日志实例。
     * @param pluginId 插件Id
     * @param pluginVersion 插件版本
     * @param publisher 安全日志发布器
     */
    public DefaultPluginLogger(String pluginId, String pluginVersion, SafePluginLogPublisher publisher) {
        this.pluginId = Objects.requireNonNull(pluginId);
        this.pluginVersion = pluginVersion;
        this.publisher = Objects.requireNonNull(publisher);
        this.logger = System.getLogger("quyvera.plugin." + pluginId);
    }

    @Override
    public void debug(String message) {
        log(PluginLogLevel.DEBUG, message, null);
    }

    @Override
    public void info(String message) {
        log(PluginLogLevel.INFO, message, null);
    }

    @Override
    public void warn(String message) {
        log(PluginLogLevel.WARN, message, null);
    }

    @Override
    public void error(String message) {
        log(PluginLogLevel.ERROR, message, null);
    }

    @Override
    public void error(String message, Throwable throwable) {
        log(PluginLogLevel.ERROR, message, throwable);
    }

    /**
     * 输出并发布插件日志。
     */
    private void log(PluginLogLevel level, String message, Throwable throwable) {
        String safeMessage = PluginLogSanitizer.sanitizeMessage(message);
        OffsetDateTime createTime = OffsetDateTime.now();
        writeConsole(level, safeMessage, throwable);
        publisher.publish(() -> new PluginLogEvent(pluginId, pluginVersion, PluginLogSource.PLUGIN, PluginLogType.MESSAGE, level, safeMessage, PluginLogSanitizer.sanitizeStackTrace(throwable), PluginLogContext.getOperatorId(), null, null, PluginLogContext.getTraceId(), Map.of(), createTime));
    }

    /**
     * 输出经过清理的JDK控制台日志。
     */
    private void writeConsole(PluginLogLevel level, String message, Throwable throwable) {
        try {
            System.Logger.Level systemLevel = toSystemLevel(level);
            if (!logger.isLoggable(systemLevel)) {
                return;
            }
            if (throwable == null) {
                logger.log(systemLevel, message);
                return;
            }
            String stackTrace = PluginLogSanitizer.sanitizeStackTrace(throwable);
            logger.log(systemLevel, message + System.lineSeparator() + stackTrace);
        } catch (RuntimeException | LinkageError ignored) {
            // 控制台日志故障不影响结构化日志发布。
        }
    }

    /**
     * 转换为JDK日志级别。
     */
    private System.Logger.Level toSystemLevel(PluginLogLevel level) {
        return switch (level) {
            case TRACE -> System.Logger.Level.TRACE;
            case DEBUG -> System.Logger.Level.DEBUG;
            case INFO -> System.Logger.Level.INFO;
            case WARN -> System.Logger.Level.WARNING;
            case ERROR -> System.Logger.Level.ERROR;
        };
    }
}