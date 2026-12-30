package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.util.UUID;

/**
 * 已安装插件存储记录。
 *
 * @param pluginId 插件ID
 * @param version 插件版本
 * @param packageId 分发包存储标识
 * @param installedAt 安装时间戳，单位毫秒
 * @author Qinloren
 * @date 2026/12/30 18:30
 */
public record PluginStorageEntry(String pluginId, String version, String packageId, long installedAt) {

    public PluginStorageEntry {
        StorageFileUtil.validateId(pluginId, "插件ID");
        if (version == null || version.isBlank() || version.length() > 64) {
            throw new IllegalArgumentException("插件版本不合法");
        }
        validatePackageId(packageId);
        if (installedAt <= 0) {
            throw new IllegalArgumentException("插件安装时间不合法");
        }
    }

    /**
     * 创建新的插件存储记录。
     */
    public static PluginStorageEntry create(String pluginId, String version) {
        return new PluginStorageEntry(pluginId, version, UUID.randomUUID().toString(), System.currentTimeMillis());
    }

    private static void validatePackageId(String packageId) {
        if (packageId == null) {
            throw new IllegalArgumentException("插件包存储标识不能为空");
        }
        UUID uuid = UUID.fromString(packageId);
        if (!uuid.toString().equals(packageId)) {
            throw new IllegalArgumentException("插件包存储标识不合法");
        }
    }
}