package com.zeeyeh.quyvera.plugin.runtime.archive;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.runtime.constant.MemoryJarConstants;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 内存JAR归档读取器。
 * @author Qinloren
 * @date 2026/12/30 17:26
 */
public final class MemoryJarReader {

    /**
     * 从内存中解析JAR归档。
     * @param jarBytes 原始JAR字节数组
     * @return 内存归档数据
     * @throws IOException 归档读取或校验失败
     */
    public MemoryJarArchive read(byte[] jarBytes) throws IOException {
        Objects.requireNonNull(jarBytes, "JAR数据不能为空");
        validateJarSize(jarBytes);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        boolean success = false;
        try {
            readEntries(jarBytes, entries);
            validateManifest(entries);
            MemoryJarArchive archive = new MemoryJarArchive(entries);
            success = true;
            return archive;
        } finally {
            if (!success) {
                clearEntries(entries);
            }
        }
    }

    private void readEntries(byte[] jarBytes, Map<String, byte[]> entries) throws IOException {
        Set<String> names = new HashSet<>();
        long totalSize = 0;
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(jarBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                validateEntry(entry, names);
                if (entry.isDirectory()) {
                    validateDirectory(input);
                } else {
                    byte[] data = readEntry(input, entry, totalSize);
                    entries.put(entry.getName(), data);
                    totalSize += data.length;
                }
                input.closeEntry();
            }
        }
    }

    private void validateJarSize(byte[] data) throws IOException {
        if (data.length == 0) {
            throw new IOException("JAR归档不能为空");
        }
        if (data.length > QypConstants.MAX_JAR_SIZE) {
            throw new IOException("JAR归档大小超过限制");
        }
    }

    private void validateEntry(ZipEntry entry, Set<String> names) throws IOException {
        String name = entry.getName();
        validateEntryName(name);
        if (!names.add(name)) {
            throw new IOException("存在重复JAR条目：" + name);
        }
        if (names.size() > MemoryJarConstants.MAX_ENTRY_COUNT) {
            throw new IOException("JAR条目数量超过限制");
        }
        if (name.startsWith(MemoryJarConstants.MULTI_RELEASE_PREFIX)) {
            throw new IOException("当前不支持多版本JAR条目：" + name);
        }
    }

    private void validateEntryName(String name) throws IOException {
        if (name == null || name.isBlank() || name.length() > MemoryJarConstants.MAX_ENTRY_NAME_LENGTH || name.startsWith("/") || name.contains("\\") || name.contains(":") || name.contains("\0")) {
            throw new IOException("非法JAR条目名称：" + name);
        }
        String path = name.endsWith("/") ? name.substring(0, name.length() - 1) : name;
        for (String segment : path.split("/", -1)) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                throw new IOException("非法JAR条目路径：" + name);
            }
        }
    }

    private void validateDirectory(ZipInputStream input) throws IOException {
        if (input.read() != -1) {
            throw new IOException("JAR目录条目不允许包含数据");
        }
    }

    private byte[] readEntry(ZipInputStream input, ZipEntry entry, long currentSize) throws IOException {
        long maximumSize = Math.min(MemoryJarConstants.MAX_ENTRY_SIZE, MemoryJarConstants.MAX_EXPANDED_SIZE - currentSize);
        if (QypConstants.PLUGIN_MANIFEST_FILE.equals(entry.getName()) || JarFile.MANIFEST_NAME.equals(entry.getName())) {
            maximumSize = Math.min(maximumSize, QypConstants.MAX_MANIFEST_SIZE);
        }
        if (entry.getSize() > maximumSize) {
            throw new IOException("JAR条目大小超过限制：" + entry.getName());
        }
        byte[] data = input.readNBytes(Math.toIntExact(maximumSize + 1));
        if (data.length > maximumSize) {
            Arrays.fill(data, (byte) 0);
            throw new IOException("JAR条目实际解压大小超过限制：" + entry.getName());
        }
        return data;
    }

    private void validateManifest(Map<String, byte[]> entries) throws IOException {
        byte[] pluginManifest = entries.get(QypConstants.PLUGIN_MANIFEST_FILE);
        if (pluginManifest == null || pluginManifest.length == 0) {
            throw new IOException("JAR缺少Quyvera插件描述文件");
        }
        byte[] javaManifest = entries.get(JarFile.MANIFEST_NAME);
        if (javaManifest != null) {
            validateJavaManifest(javaManifest);
        }
    }

    private void validateJavaManifest(byte[] data) throws IOException {
        Manifest manifest = new Manifest(new ByteArrayInputStream(data));
        Attributes attributes = manifest.getMainAttributes();
        if (attributes.getValue(Attributes.Name.CLASS_PATH) != null) {
            throw new IOException("插件JAR不允许使用Manifest Class-Path，请将私有依赖打包进插件");
        }
        if ("true".equalsIgnoreCase(attributes.getValue("Multi-Release"))) {
            throw new IOException("当前不支持Multi-Release JAR");
        }
        if (isSealed(attributes)) {
            throw new IOException("当前不支持密封Java包");
        }
        for (Attributes value : manifest.getEntries().values()) {
            if (isSealed(value)) {
                throw new IOException("当前不支持密封Java包");
            }
        }
    }

    private boolean isSealed(Attributes attributes) {
        return "true".equalsIgnoreCase(attributes.getValue("Sealed"));
    }

    private void clearEntries(Map<String, byte[]> entries) {
        entries.values().forEach(data -> Arrays.fill(data, (byte) 0));
        entries.clear();
    }
}