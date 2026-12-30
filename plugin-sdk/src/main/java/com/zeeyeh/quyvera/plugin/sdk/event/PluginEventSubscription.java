package com.zeeyeh.quyvera.plugin.sdk.event;

/**
 * 插件事件订阅，用于取消事件订阅.
 * @author Qinloren
 * @date 2026/12/29 12:30
 */
public interface PluginEventSubscription extends AutoCloseable {

    /**
     * 取消事件订阅.
     */
    @Override
    void close();
}
