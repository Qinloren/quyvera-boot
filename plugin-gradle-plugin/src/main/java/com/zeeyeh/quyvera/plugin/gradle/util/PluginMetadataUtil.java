package com.zeeyeh.quyvera.plugin.gradle.util;

import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypManifestValidator;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 插件元数据处理工具。
 * @author Qinloren
 * @date 2026/12/30 16:14
 */
public final class PluginMetadataUtil {

    private PluginMetadataUtil() {
    }

    /**
     * 创建并校验插件基础元数据。
     */
    public static PluginMeta createMeta(String id, String name, String version, String description, String apiVersion, String mainClass, List<String> authors) {
        PluginMeta meta = new PluginMeta(id, name, version, description, apiVersion, mainClass, authors.toArray(String[]::new));
        QypManifestValidator validator = new QypManifestValidator(CryptoRegistry.createDefault());
        validator.validatePlugin(meta);
        return meta;
    }


    /**
     * 创建运行时插件描述文件数据.
     */
    public static Map<String, Object> createManifest(PluginMeta meta, List<String> patchProviders, Map<String, String> dependencies, Map<String, Object> defaultConfig, List<String> exports) {
        Map<String, Object> manifest = new LinkedHashMap<>();
        manifest.put("schema-version", 1);
        manifest.put("id", meta.id());
        manifest.put("name", meta.name());
        manifest.put("version", meta.version());
        manifest.put("description", meta.description());
        manifest.put("api-version", meta.apiVersion());
        manifest.put("main-class", meta.mainClass());
        manifest.put("authors", List.of(meta.authors()));
        manifest.put("patch-providers", List.copyOf(patchProviders));
        manifest.put("dependencies", createDependencies(dependencies));
        manifest.put("exports", List.copyOf(exports));
        manifest.put("config", new LinkedHashMap<>(defaultConfig));
        return manifest;
    }


    private static List<Map<String, String>> createDependencies(Map<String, String> dependencies) {
        return dependencies.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> Map.of("id", entry.getKey(), "version", entry.getValue()))
                .toList();
    }
}