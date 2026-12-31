package com.zeeyeh.quyvera.plugin.runtime.discovery;

import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginLoader;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.storage.PluginPackageStorage;
import com.zeeyeh.quyvera.plugin.runtime.storage.PluginStorageEntry;
import com.zeeyeh.quyvera.plugin.runtime.storage.PluginStorageRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 根据持久化安装记录发现插件，不执行插件代码。
 * @author Qinloren
 * @date 2026/12/30 13:10
 */
public final class PluginScanner {

    /**
     * 受管插件分发包及验证后的描述信息。
     *
     * @param jar 加密QYP分发包路径
     * @param manifest 插件描述信息
     */
    public record Candidate(
            Path jar,
            PluginManifest manifest
    ) {
    }

    private final PluginStorageRegistry storageRegistry;

    private final PluginPackageStorage packageStorage;

    private final PluginLoader loader;

    public PluginScanner(PluginStorageRegistry storageRegistry, PluginPackageStorage packageStorage, PluginLoader loader) {
        this.storageRegistry = Objects.requireNonNull(storageRegistry);
        this.packageStorage = Objects.requireNonNull(packageStorage);
        this.loader = Objects.requireNonNull(loader);
    }

    /**
     * 扫描全部已安装的插件。
     *
     * @return 已验证的插件列表
     * @throws IOException 插件扫描失败
     */
    public List<Candidate> scan() throws IOException {
        List<Candidate> result = new ArrayList<>();
        for (PluginStorageEntry entry : storageRegistry.list()) {
            result.add(readCandidate(entry));
        }
        return List.copyOf(result);
    }

    private Candidate readCandidate(PluginStorageEntry entry) throws IOException {
        Path packagePath = packageStorage.resolve(entry);
        if (Files.notExists(packagePath, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_NOT_FOUND, "已安装插件的QYP文件不存在: " + entry.pluginId());
        }
        if (!packageStorage.exists(entry)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_FILE_INVALID, "插件QYP分发包不是普通文件: " + entry.pluginId());
        }
        PluginManifest manifest;
        try {
            manifest = loader.readManifest(packagePath);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_MANIFEST_READ_FAILED, e);
        }
        validateEntry(entry, manifest);
        return new Candidate(packagePath, manifest);
    }

    private void validateEntry(PluginStorageEntry entry, PluginManifest manifest) {
        if (!entry.pluginId().equals(manifest.pluginMeta().id())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_PLUGIN_ID_MISMATCH, "记录ID: " + entry.pluginId() + "，实际ID: " + manifest.pluginMeta().id());
        }
        if (!entry.version().equals(manifest.pluginMeta().version())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_PLUGIN_VERSION_MISMATCH, "记录版本: " + entry.version() + "，实际版本: " + manifest.pluginMeta().version());
        }
    }
}