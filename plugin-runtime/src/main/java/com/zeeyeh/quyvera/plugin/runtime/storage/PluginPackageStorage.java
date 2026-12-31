package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.*;

/**
 * 加密插件分发包持久化存储。
 * @author Qinloren
 * @date 2026/12/30 18:33
 */
public final class PluginPackageStorage {

    private final Path packagesDirectory;
    private final QypPackageManager packageManager;

    public PluginPackageStorage(Path rootDirectory, QypPackageManager packageManager) throws IOException {
        Path root = StorageFileUtil.initializeDirectory(rootDirectory);
        this.packagesDirectory = StorageFileUtil.initializeDirectory(root.resolve(PluginStorageConstants.PACKAGES_DIRECTORY));
        this.packageManager = Objects.requireNonNull(packageManager);
    }

    /**
     * 验证并保存加密插件分发包。
     * @param source 原始QYP分发包路径
     * @return 新的插件存储记录
     */
    public synchronized PluginStorageEntry store(Path source) throws IOException {
        validateSource(source);
        Path temporaryFile = Files.createTempFile(packagesDirectory, ".install-", ".tmp");
        try {
            copyPackage(source, temporaryFile);
            QypManifest manifest = packageManager.verify(temporaryFile);
            PluginStorageEntry entry = PluginStorageEntry.create(manifest.plugin().id(), manifest.plugin().version());
            Path target = resolve(entry);
            Files.move(temporaryFile, target);
            return entry;
        } catch (IOException | RuntimeException | Error failure) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException | RuntimeException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    /**
     * 获取插件加密分发包存储路径。
     */
    public Path resolve(PluginStorageEntry entry) {
        Objects.requireNonNull(entry, "插件存储记录不能为空");
        return packagesDirectory.resolve(entry.packageId() + QypConstants.FILE_EXTENSION);
    }

    /**
     * 判断对应的加密分发包是否存在。
     */
    public boolean exists(PluginStorageEntry entry) {
        return Files.isRegularFile(resolve(entry), LinkOption.NOFOLLOW_LINKS);
    }

    /**
     * 删除指定插件的加密分发包。
     */
    public synchronized boolean delete(PluginStorageEntry entry) throws IOException {
        Path target = resolve(entry);
        if (Files.notExists(target, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("插件包存储目标不是普通文件：" + target);
        }
        return Files.deleteIfExists(target);
    }

    public Path getPackagesDirectory() {
        return packagesDirectory;
    }

    private void validateSource(Path source) throws IOException {
        Objects.requireNonNull(source, "插件分发包路径不能为空");
        if (Files.notExists(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_SOURCE_NOT_FOUND);
        }
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_SOURCE_INVALID);
        }
        long size = Files.size(source);
        if (size <= 0) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_EMPTY);
        }
        if (size > QypConstants.MAX_PACKAGE_SIZE) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_SIZE_EXCEEDED);
        }
    }

    private void copyPackage(Path source, Path target) throws IOException {
        byte[] buffer = new byte[PluginStorageConstants.COPY_BUFFER_SIZE];
        long totalSize = 0;
        try (InputStream input = Files.newInputStream(source);
             OutputStream output = Files.newOutputStream(target)) {
            int length;
            while ((length = input.read(buffer)) != -1) {
                totalSize += length;
                if (totalSize > QypConstants.MAX_PACKAGE_SIZE) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_SIZE_EXCEEDED);
                }
                output.write(buffer, 0, length);
            }
        }
        if (totalSize == 0) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_EMPTY);
        }
    }

    /**
     * 查找未被插件注册表引用的QYP文件。
     *
     * @param records 当前插件存储记录
     * @return 孤立插件文件路径
     * @throws IOException 目录读取失败
     */
    public synchronized List<Path> findOrphanPackages(Collection<PluginStorageEntry> records) throws IOException {
        Set<Path> referenced = new HashSet<>();
        for (PluginStorageEntry record : records) {
            referenced.add(resolve(record));
        }
        try (var files = Files.list(packagesDirectory)) {
            return files.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                    .filter(path -> path.getFileName().toString().endsWith(QypConstants.FILE_EXTENSION))
                    .filter(path -> !referenced.contains(path))
                    .sorted()
                    .toList();
        }
    }
}