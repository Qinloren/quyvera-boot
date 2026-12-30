package com.zeeyeh.quyvera.plugin.pkg.model;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 已验证并解密的插件分发包内容。
 * @author Qinloren
 * @date 2026/12/30 15:54
 */
public final class QypPackageContent implements AutoCloseable {

    private final QypManifest manifest;

    private final Map<String, byte[]> resources;

    private byte[] jarBytes;

    public QypPackageContent(
            QypManifest manifest,
            byte[] jarBytes,
            Map<String, byte[]> resources
    ) {
        this.manifest = Objects.requireNonNull(manifest);
        this.jarBytes = Objects.requireNonNull(jarBytes).clone();
        this.resources = copyResources(resources);
    }

    public QypManifest getManifest() {
        return manifest;
    }

    /**
     * 获取解密后的JAR字节数据。
     */
    public synchronized byte[] getJarBytes() {
        ensureOpen();
        return jarBytes.clone();
    }

    public synchronized int getJarSize() {
        ensureOpen();
        return jarBytes.length;
    }

    public Map<String, byte[]> getResources() {
        return copyResources(resources);
    }

    public synchronized boolean isClosed() {
        return jarBytes == null;
    }

    /**
     * 清理当前对象持有的明文数据。
     */
    @Override
    public synchronized void close() {
        if (jarBytes != null) {
            Arrays.fill(jarBytes, (byte) 0);
            jarBytes = null;
        }
    }

    private void ensureOpen() {
        if (jarBytes == null) {
            throw new IllegalStateException("插件包内容已经释放");
        }
    }

    private Map<String, byte[]> copyResources(Map<String, byte[]> source) {
        Objects.requireNonNull(source);

        Map<String, byte[]> copy = new LinkedHashMap<>();
        source.forEach((name, data) -> copy.put(name, data.clone()));

        return Map.copyOf(copy);
    }
}
