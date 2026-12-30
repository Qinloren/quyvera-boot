package com.zeeyeh.quyvera.plugin.sdk.event;

/**
 * 插件事件监听器.
 * @author Qinloren
 * @date 2026/12/29 12:27
 */
public interface PluginEventListener<E extends PluginEvent> {

    /**
     * 处理插件事件.
     * @param event 插件事件
     */
    void on(E event);
}
