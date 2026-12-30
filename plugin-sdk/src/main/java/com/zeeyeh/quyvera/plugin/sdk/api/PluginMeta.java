package com.zeeyeh.quyvera.plugin.sdk.api;

import java.util.Arrays;
import java.util.Objects;

/**
 * 插件元数据信息.
 *
 * @param id          插件Id
 * @param name        插件名称
 * @param version     插件版本
 * @param description 插件描述
 * @param apiVersion  插件 api 版本
 * @param mainClass   插件主类
 * @param authors      插件作者列表
 * @author Qinloren
 * @date 2026/12/29 12:09
 */
public record PluginMeta(String id, String name, String version, String description, String apiVersion,
    String mainClass,
    String[] authors) {
    public PluginMeta {
        id = requireText(id, "插件ID");
        name = requireText(name, "插件名称");
        version = requireText(version, "插件版本");
        apiVersion = requireText(apiVersion, "插件API版本");
        mainClass = requireText(mainClass, "插件主类");

        description = Objects.requireNonNullElse(description, "");

        authors = authors == null ? new String[0] : authors.clone();
    }

    /**
     * 获取插件作者列表.
     */
    @Override
    public String[] authors() {
        return authors.clone();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof PluginMeta meta)) {
            return false;
        }
        return id.equals(meta.id) && name.equals(meta.name) && version.equals(meta.version)
            && description.equals(meta.description) && apiVersion.equals(meta.apiVersion)
            && mainClass.equals(meta.mainClass) && Arrays.equals(authors, meta.authors);
    }

    @Override
    public int hashCode() {
        return 31 * Objects.hash(id, name, version, description, apiVersion, mainClass) + Arrays.hashCode(authors);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + "不能为空");
        }
        return value.trim();
    }
}
