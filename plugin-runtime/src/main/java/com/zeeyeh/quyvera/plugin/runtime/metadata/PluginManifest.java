package com.zeeyeh.quyvera.plugin.runtime.metadata;

import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfigUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 插件JAR中的声明。版本使用精确匹配；*表示任意插件版本.
 * @param pluginMeta 插件元数据
 * @param patchProviders 字节码转换提供者
 * @param dependencies 插件依赖
 * @param defaultConfig 默认配置
 * @param exports 对外导出的API包
 * @author Qinloren
 * @date 2026/12/30 13:13
 */
public record PluginManifest(PluginMeta pluginMeta, List<String> patchProviders, Map<String, String> dependencies, Map<String, Object> defaultConfig, List<String> exports) {

    private static final Pattern ID = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");
    private static final Pattern PACKAGE_NAME = Pattern.compile("[a-zA-Z_$][a-zA-Z0-9_$]*" + "(\\.[a-zA-Z_$][a-zA-Z0-9_$]*)*");
    private static final List<String> RESERVED_PACKAGES = List.of(
            "java",
            "javax",
            "jdk",
            "sun",
            "com.sun",
            "com.zeeyeh.quyvera",
            "org.objectweb.asm"
    );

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
        defaultConfig = PluginConfigUtil.freeze(defaultConfig);
        exports = List.copyOf(exports);
        validateExports(exports);
    }

    /**
     * 兼容旧的插件描述构造方式.
     */
    public PluginManifest(PluginMeta pluginMeta, List<String> patchProviders, Map<String, String> dependencies, Map<String, Object> defaultConfig) {
        this(pluginMeta, patchProviders, dependencies, defaultConfig, List.of());
    }

    /**
     * 校验插件ID.
     *
     * @param id 插件ID
     * @return 已校验的插件ID
     */
    public static String validateId(String id) {
        if (id == null || !ID.matcher(id).matches()) {
            throw new IllegalArgumentException("非法插件ID: " + id);
        }
        return id;
    }

    /**
     * 校验导出包声明.
     *
     * @param exports 导出包列表
     */
    public static void validateExports(List<String> exports) {
        if (exports.size() > 128) {
            throw new IllegalArgumentException("导出包数量超过限制");
        }
        if (new HashSet<>(exports).size() != exports.size()) {
            throw new IllegalArgumentException("存在重复导出包");
        }
        for (String name : exports) {
            validateExportPackage(name);
        }
    }

    private static void validateExportPackage(String name) {
        if (name == null || name.length() > 256 || !PACKAGE_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("非法导出包名: " + name);
        }
        for (String reserved : RESERVED_PACKAGES) {
            if (name.equals(reserved) || name.startsWith(reserved + ".") || reserved.startsWith(name + ".")) {
                throw new IllegalArgumentException("禁止导出宿主保留包: " + name);
            }
        }
    }
}