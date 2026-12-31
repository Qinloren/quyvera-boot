package com.zeeyeh.quyvera.plugin.sdk.api;

import java.util.Objects;

/**
 * 插件统一入口基类.
 * @author Qinloren
 * @date 2026/12/29 12:17
 */
public abstract class QuyveraPlugin {
    private final PluginMeta pluginMeta;
    private volatile PluginContext pluginContext;

    protected QuyveraPlugin(PluginMeta pluginMeta) {
        this.pluginMeta = Objects.requireNonNull(pluginMeta);
    }

    /**
     * 插件加载.
     */
    public void onLoad() {
    }

    /**
     * 插件启用.
     */
    public abstract void onEnable();

    /**
     * 插件禁用.
     */
    public abstract void onDisable();

    /**
     * 插件卸载.
     */
    public void onUnload() {
    }

    /** 由Runtime在onLoad之前调用，仅允许初始化一次. */
    public final synchronized void initializeContext(PluginContext context) {
        Objects.requireNonNull(context);
        if (pluginContext != null) {
            throw new IllegalStateException("插件上下文已初始化");
        }
        if (!pluginMeta.id().equals(context.getPluginId())) {
            throw new IllegalArgumentException("插件上下文不匹配");
        }
        pluginContext = context;
    }

    /** 从onLoad开始提供上下文. */
    public final PluginContext getPluginContext() {
        PluginContext context = pluginContext;
        if (context == null) {
            throw new IllegalStateException("插件上下文尚未初始化");
        }
        return context;
    }

    /**
     * 获取插件元数据.
     * @return 插件元数据
     */
    public final PluginMeta getPluginMeta() {
        return pluginMeta;
    }
}
