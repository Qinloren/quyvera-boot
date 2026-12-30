package com.zeeyeh.quyvera.plugin.runtime.config;

import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfig;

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
    private final Map<String, Object> values;
    public DefaultPluginConfig(Map<String, Object> values) {
        this.values = Map.copyOf(values);
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        Objects.requireNonNull(type);
        Object value = values.get(key);
        if (value == null) {
            return Optional.empty();
        }
        if (!type.isInstance(value)) {
            throw new IllegalArgumentException("配置类型不匹配: " + key + "，需要 " + type.getName());
        }
        return Optional.of(type.cast(value));
    }

    @Override
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override
    public Set<String> getKeys() {
        return values.keySet();
    }
}
