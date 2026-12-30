package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONWriter;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.*;

/**
 * 已安装插件存储注册表。
 * @author Qinloren
 * @date 2026/12/30 18:31
 */
public final class PluginStorageRegistry {

    private final Path registryFile;
    private Map<String, PluginStorageEntry> entries;

    public PluginStorageRegistry(Path rootDirectory) throws IOException {
        Path root = StorageFileUtil.initializeDirectory(rootDirectory);
        this.registryFile = root.resolve(
                PluginStorageConstants.REGISTRY_FILE
        );
        this.entries = load();
    }

    /**
     * 获取全部插件存储记录。
     */
    public synchronized List<PluginStorageEntry> list() {
        return entries.values()
                .stream()
                .sorted(Comparator.comparing(PluginStorageEntry::pluginId))
                .toList();
    }

    /**
     * 获取指定插件存储记录。
     */
    public synchronized Optional<PluginStorageEntry> find(String pluginId) {
        StorageFileUtil.validateId(pluginId, "插件ID");
        return Optional.ofNullable(entries.get(pluginId));
    }

    public synchronized boolean contains(String pluginId) {
        StorageFileUtil.validateId(pluginId, "插件ID");
        return entries.containsKey(pluginId);
    }

    /**
     * 注册新的插件存储记录。
     */
    public synchronized void register(PluginStorageEntry entry) throws IOException {
        Objects.requireNonNull(entry, "插件存储记录不能为空");
        if (entries.containsKey(entry.pluginId())) {
            throw new IllegalStateException("插件存储记录已经存在：" + entry.pluginId());
        }
        Map<String, PluginStorageEntry> updated = new LinkedHashMap<>(entries);
        updated.put(entry.pluginId(), entry);
        commit(updated);
    }

    /**
     * 替换指定插件存储记录。
     * @return 替换前的插件存储记录
     */
    public synchronized PluginStorageEntry replace(PluginStorageEntry entry) throws IOException {
        Objects.requireNonNull(entry, "插件存储记录不能为空");
        PluginStorageEntry previous = entries.get(entry.pluginId());
        if (previous == null) {
            throw new IllegalStateException("插件存储记录不存在：" + entry.pluginId());
        }
        Map<String, PluginStorageEntry> updated = new LinkedHashMap<>(entries);
        updated.put(entry.pluginId(), entry);
        commit(updated);
        return previous;
    }

    /**
     * 移除插件存储记录。
     */
    public synchronized Optional<PluginStorageEntry> remove(String pluginId) throws IOException {
        StorageFileUtil.validateId(pluginId, "插件ID");
        PluginStorageEntry previous = entries.get(pluginId);
        if (previous == null) {
            return Optional.empty();
        }
        Map<String, PluginStorageEntry> updated = new LinkedHashMap<>(entries);
        updated.remove(pluginId);
        commit(updated);
        return Optional.of(previous);
    }

    /**
     * 重新读取磁盘中的插件存储记录。
     */
    public synchronized void reload() throws IOException {
        entries = load();
    }

    private Map<String, PluginStorageEntry> load() throws IOException {
        if (Files.notExists(registryFile, LinkOption.NOFOLLOW_LINKS)) {
            return Map.of();
        }
        byte[] data = StorageFileUtil.readBytes(registryFile, PluginStorageConstants.MAX_REGISTRY_SIZE);
        try {
            String json = new String(data, StandardCharsets.UTF_8);
            List<PluginStorageEntry> records = JSON.parseArray(json, PluginStorageEntry.class);
            return createIndex(records);
        } catch (JSONException | IllegalArgumentException e) {
            throw new IOException("插件存储注册表解析失败", e);
        }
    }

    private Map<String, PluginStorageEntry> createIndex(List<PluginStorageEntry> records) throws IOException {
        if (records == null || records.size() > PluginStorageConstants.MAX_REGISTRY_ENTRIES) {
            throw new IOException("插件存储注册表记录数量不合法");
        }
        Map<String, PluginStorageEntry> index = new LinkedHashMap<>();
        for (PluginStorageEntry entry : records) {
            if (entry == null) {
                throw new IOException("插件存储记录不能为空");
            }
            if (index.putIfAbsent(entry.pluginId(), entry) != null) {
                throw new IOException("插件存储注册表存在重复插件ID：" + entry.pluginId());
            }
        }
        validatePackageIdentities(index);
        return Map.copyOf(index);
    }

    private void validatePackageIdentities(Map<String, PluginStorageEntry> records) throws IOException {
        long distinctCount = records.values()
                .stream()
                .map(PluginStorageEntry::packageId)
                .distinct()
                .count();
        if (distinctCount != records.size()) {
            throw new IOException("插件存储注册表存在重复包存储标识");
        }
    }

    private void commit(Map<String, PluginStorageEntry> updated) throws IOException {
        if (updated.size() > PluginStorageConstants.MAX_REGISTRY_ENTRIES) {
            throw new IOException("插件存储记录数量超过限制");
        }
        validatePackageIdentities(updated);
        List<PluginStorageEntry> records = updated.values()
                .stream()
                .sorted(Comparator.comparing(PluginStorageEntry::pluginId))
                .toList();
        byte[] data = JSON.toJSONBytes(records, JSONWriter.Feature.PrettyFormat);
        if (data.length > PluginStorageConstants.MAX_REGISTRY_SIZE) {
            throw new IOException("插件存储注册表大小超过限制");
        }
        StorageFileUtil.writeAtomically(registryFile, data);
        entries = Map.copyOf(updated);
    }
}