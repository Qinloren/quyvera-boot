package com.zeeyeh.quyvera.plugin.runtime.metadata;

import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 插件JAR中的声明。版本使用精确匹配；*表示任意插件版本.
 * @param pluginMeta 插件元数据
 * @param patchProviders 依赖的PatchProvider列表
 * @param dependencies 依赖的插件列表
 * @param defaultConfig 默认配置
 * @author Qinloren
 * @date 2026/12/30 13:13
 */
public record PluginManifest(PluginMeta pluginMeta, List<String> patchProviders,
    Map<String, String> dependencies, Map<String, Object> defaultConfig) {
    private static final Pattern ID = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");
    public PluginManifest {
        Objects.requireNonNull(pluginMeta);
        validateId(pluginMeta.id());
        patchProviders = List.copyOf(patchProviders);
        if (new HashSet<>(patchProviders).size() != patchProviders.size()) {
            throw new IllegalArgumentException("重复PatchProvider");
        }
        dependencies = Map.copyOf(dependencies);
        dependencies.keySet().forEach(PluginManifest::validateId);
        if (dependencies.containsKey(pluginMeta.id())) {
            throw new IllegalArgumentException("插件不能依赖自身");
        }
        defaultConfig = Map.copyOf(defaultConfig);
    }

    public static String validateId(String id) {
        if (id == null || !ID.matcher(id).matches()) {
            throw new IllegalArgumentException("非法插件ID: " + id);
        }
        return id;
    }
}
