package com.zeeyeh.quyvera.plugin.runtime.config;

import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfigUtil;

import java.util.Map;

/**
 * 插件配置管理快照。
 * @param defaultConfig 默认配置
 * @param customConfig 用户配置
 * @param effectiveConfig 当前生效配置
 * @author Qinloren
 * @date 2026/12/31 19:17
 */
public record PluginConfigSnapshot(Map<String, Object> defaultConfig, Map<String, Object> customConfig, Map<String, Object> effectiveConfig) {

    public PluginConfigSnapshot {
        defaultConfig = PluginConfigUtil.freeze(defaultConfig);
        customConfig = PluginConfigUtil.freeze(customConfig);
        effectiveConfig = PluginConfigUtil.freeze(effectiveConfig);
    }

    /**
     * 创建配置快照。
     * @param defaults 默认配置
     * @param custom 用户配置
     * @return 配置快照
     */
    public static PluginConfigSnapshot of(Map<String, Object> defaults, Map<String, Object> custom) {
        return new PluginConfigSnapshot(defaults, custom, PluginConfigUtil.merge(defaults, custom));
    }

    /**
     * 避免配置内容被意外输出到日志。
     * @return 安全的快照描述
     */
    @Override
    public String toString() {
        return "PluginConfigSnapshot[defaultKeys=" + defaultConfig.size() + ", customKeys=" + customConfig.size() + ", effectiveKeys=" + effectiveConfig.size() + "]";
    }
}