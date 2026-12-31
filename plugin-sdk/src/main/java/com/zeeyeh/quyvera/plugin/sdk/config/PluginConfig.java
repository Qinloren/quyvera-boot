package com.zeeyeh.quyvera.plugin.sdk.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 插件配置.
 * @author Qinloren
 * @date 2026/12/29 12:24
 */
public interface PluginConfig {

    /**
     * 获取配置项的值.
     * @param path 配置项的路径
     * @param type 配置项的类型
     * @return 配置项的值
     * @param <T> 配置项的类型
     */
    <T> Optional<T> get(String path, Class<T> type);

    /**
     * 获取配置项的值，如果不存在则返回默认值.
     * @param path 配置项的路径
     * @param type 配置项的类型
     * @param defaultValue 默认值
     * @return 配置项的值，如果不存在则返回默认值
     * @param <T> 配置项的类型
     */
    default <T> T getOrDefault(String path, Class<T> type, T defaultValue) {
        return get(path, type).orElse(defaultValue);
    }

    /**
     * 检查配置项是否存在.
     * @param path 配置项的路径
     * @return 配置项是否存在
     */
    boolean contains(String path);

    /**
     * 获取所有配置项的键.
     * @return 配置项的键的集合
     */
    Set<String> getKeys();

    /**
     * 获取完整配置快照.
     * @return 配置快照
     */
    default Map<String, Object> getValues() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String key : getKeys()) {
            get(key, Object.class).ifPresent(value -> result.put(key, value));
        }
        return Map.copyOf(result);
    }
}
