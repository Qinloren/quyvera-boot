package com.zeeyeh.quyvera.plugin.runtime.config;

import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfig;
import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfigUtil;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 每次激活时读取不可变配置；类型严格匹配，不自动进行任意反序列化.
 * @author Qinloren
 * @date 2026/12/30 13:09
 */
public final class DefaultPluginConfig implements PluginConfig {

    private volatile Map<String, Object> values;

    /**
     * 创建插件配置.
     * @param values 初始配置
     */
    public DefaultPluginConfig(Map<String, Object> values) {
        this.values = PluginConfigUtil.freeze(values);
    }

    @Override
    public <T> Optional<T> get(String path, Class<T> type) {
        Objects.requireNonNull(type, "配置类型不能为空");
        Object value = PluginConfigUtil.resolve(values, path);
        if (value == null) {
            return Optional.empty();
        }
        if (!type.isInstance(value)) {
            throw new IllegalArgumentException("配置类型不匹配: " + path + "，需要 " + type.getName());
        }
        return Optional.of(type.cast(value));
    }

    @Override
    public boolean contains(String path) {
        return PluginConfigUtil.resolve(values, path) != null;
    }

    @Override
    public Set<String> getKeys() {
        return values.keySet();
    }

    @Override
    public Map<String, Object> getValues() {
        return values;
    }

    /**
     * 替换当前生效配置.
     * @param values 新配置
     */
    void replace(Map<String, Object> values) {
        this.values = PluginConfigUtil.freeze(values);
    }
}