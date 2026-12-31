package com.zeeyeh.quyvera.plugin.sdk.logging;

/**
 * 插件运行日志接收器。
 * 实现类应保证线程安全，避免长时间阻塞调用线程。
 * @author Qinloren
 * @date 2026/12/31 16:55
 */
@FunctionalInterface
public interface PluginLogSink {

    /**
     * 接收插件运行日志事件。
     *
     * @param event 日志事件
     */
    void publish(PluginLogEvent event);

    /**
     * 创建空日志接收器。
     *
     * @return 空日志接收器
     */
    static PluginLogSink noop() {
        return event -> {
            // 不处理日志事件。
        };
    }
}