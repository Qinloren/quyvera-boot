package com.zeeyeh.quyvera.plugin.sdk.event;

/**
 * 插件事件发布器.
 * @author Qinloren
 * @date 2026/12/29 12:28
 */
public interface PluginEventPublisher {

    /**
     * 发布事件.
     * @param event 事件对象
     */
    void publish(PluginEvent event);
}
