package com.zeeyeh.quyvera.plugin.sdk.logging;

/**
 * 插件日志.
 * @author Qinloren
 * @date 2026/12/29 12:22
 */
public interface PluginLogger {

    /**
     * 调试日志.
     * @param message 日志内容
     */
    void debug(String message);

    /**
     * 信息日志.
     * @param message 日志内容
     */
    void info(String message);

    /**
     * 警告日志.
     * @param message 日志内容
     */
    void warn(String message);

    /**
     * 错误日志.
     * @param message 日志内容
     */
    void error(String message);

    /**
     * 错误日志.
     * @param message 日志内容
     * @param throwable 异常对象
     */
    void error(String message, Throwable throwable);
}
