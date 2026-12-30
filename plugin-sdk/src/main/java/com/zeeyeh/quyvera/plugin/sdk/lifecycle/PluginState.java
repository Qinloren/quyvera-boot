package com.zeeyeh.quyvera.plugin.sdk.lifecycle;

/**
 * 插件状态.
 * @author Qinloren
 * @date 2026/12/29 12:20
 */
public enum PluginState {

    /**
     * 插件已发现.
     */
    DISCOVERED,

    /**
     * 插件已加载.
     */
    LOADED,

    /**
     * 插件已启用.
     */
    ENABLED,

    /**
     * 插件加载失败.
     */
    FAILED,

    /**
     * 插件已卸载.
     */
    UNLOADED,

    /** 插件已禁用. */
    DISABLED
}
