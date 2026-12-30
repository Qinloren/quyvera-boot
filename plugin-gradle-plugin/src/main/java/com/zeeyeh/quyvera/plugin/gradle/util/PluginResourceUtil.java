package com.zeeyeh.quyvera.plugin.gradle.util;

import com.zeeyeh.quyvera.plugin.pkg.validation.QypEntryValidator;

import org.gradle.api.GradleException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * QYP附加资源处理工具。
 * @author Qinloren
 * @date 2026/12/30 16:28
 */
public final class PluginResourceUtil {

    private PluginResourceUtil() {
    }

    /**
     * 读取插件分发包附加资源。
     */
    public static Map<String, byte[]> readResources(Path directory) {
        if (!Files.exists(directory)) {
            return Map.of();
        }
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            throw new GradleException("插件附加资源路径不是普通目录");
        }
        Map<String, byte[]> resources = new LinkedHashMap<>();
        try (Stream<Path> stream = Files.list(directory)) {
            List<Path> files = stream.sorted().toList();
            for (Path file : files) {
                String name = file.getFileName().toString();
                resources.put(name, readResource(file, name));
            }
            return Map.copyOf(resources);
        } catch (IOException e) {
            throw new GradleException("读取插件附加资源失败", e);
        }
    }

    private static byte[] readResource(Path file, String name) throws IOException {
        if (!QypEntryValidator.isResource(name)) {
            throw new GradleException("不支持的插件附加资源：" + name);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new GradleException("非法插件附加资源：" + file);
        }
        int maximumSize = Math.toIntExact(QypEntryValidator.getMaximumSize(name));
        try (InputStream input = Files.newInputStream(file)) {
            byte[] data = input.readNBytes(maximumSize + 1);
            QypEntryValidator.validateSize(name, data.length);
            return data;
        }
    }
}