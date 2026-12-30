package com.zeeyeh.quyvera.plugin.sdk.event;

/**
 * 插件事件订阅器.
 * @author Qinloren
 * @date 2026/12/29 12:29
 */
public interface PluginEventSubscriber {

    /**
     * 订阅插件事件.
     * @param eventType 事件类型
     * @param listener 监听器
     * @return 可关闭的插件事件订阅句柄
     * @param <E> 事件类型
     */
    <E extends PluginEvent> PluginEventSubscription subscriber(Class<E> eventType,
        PluginEventListener<? super E> listener);
}
