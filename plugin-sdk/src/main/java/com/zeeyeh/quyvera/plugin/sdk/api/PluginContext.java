package com.zeeyeh.quyvera.plugin.sdk.api;

import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfig;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEventPublisher;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEventSubscriber;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionRegistry;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogger;

/**
 * 插件运行上下文.
 *
 * @author Qinloren
 * @date 2026/12/29 14:01
 */
public interface PluginContext {

    /**
     * 获取插件元数据.
     */
    PluginMeta getPluginMeta();

    /**
     * 获取插件ID.
     */
    default String getPluginId() {
        return getPluginMeta().id();
    }

    /**
     * 获取插件日志.
     */
    PluginLogger getLogger();

    /**
     * 获取插件配置.
     */
    PluginConfig getConfig();

    /**
     * 获取事件发布器.
     */
    PluginEventPublisher getEventPublisher();

    /**
     * 获取事件订阅器.
     */
    PluginEventSubscriber getEventSubscriber();

    /**
     * 获取扩展注册中心.
     */
    ExtensionRegistry getExtensionRegistry();
}
