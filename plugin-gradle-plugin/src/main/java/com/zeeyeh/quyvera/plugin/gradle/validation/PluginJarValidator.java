package com.zeeyeh.quyvera.plugin.gradle.validation;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import org.gradle.api.GradleException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 插件JAR构建产物校验器。
 * @author Qinloren
 * @date 2026/12/30 16:26
 */
public final class PluginJarValidator {

    private static final List<String> FORBIDDEN_PREFIXES = List.of(
            "com/zeeyeh/quyvera/plugin/sdk/",
            "com/zeeyeh/quyvera/plugin/runtime/",
            "com/zeeyeh/quyvera/plugin/weaver/",
            "com/zeeyeh/quyvera/plugin/pkg/",
            "com/zeeyeh/quyvera/plugin/gradle/"
    );

    private static final Set<String> FORBIDDEN_FILES = Set.of(
            "encryption.key",
            "signing-private.key",
            "signing-private.pem"
    );

    private static final int MAX_JAR_ENTRY_COUNT = 100_000;

    private PluginJarValidator() {
    }

    /**
     * 校验插件JAR构建产物。
     */
    public static void validate(Path file, Path manifestFile, String mainClass, List<String> patchProviders) {
        validateFile(file);
        try (JarFile jarFile = new JarFile(file.toFile())) {
            validateEntries(jarFile);
            validateManifest(jarFile, manifestFile);
            validateClass(jarFile, mainClass);
            for (String provider : patchProviders) {
                validateClass(jarFile, provider);
            }
        } catch (IOException e) {
            throw new GradleException("插件JAR校验失败", e);
        }
    }

    private static void validateFile(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new GradleException("插件JAR文件不存在：" + file);
        }
        try {
            long size = Files.size(file);
            if (size <= 0 || size > QypConstants.MAX_JAR_SIZE) {
                throw new GradleException("插件JAR文件大小不合法");
            }
        } catch (IOException e) {
            throw new GradleException("读取插件JAR文件信息失败", e);
        }
    }

    private static void validateEntries(JarFile jarFile) {
        Set<String> names = new HashSet<>();
        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();
            if (!names.add(name)) {
                throw new GradleException("存在重复JAR条目：" + name);
            }
            if (names.size() > MAX_JAR_ENTRY_COUNT) {
                throw new GradleException("插件JAR条目数量超过限制");
            }
            validateEntryName(name);
            if (!entry.isDirectory()) {
                validateForbiddenEntry(name);
            }
        }
    }

    private static void validateEntryName(String name) {
        if (name.isBlank() || name.startsWith("/") || name.contains("\\") || name.contains(":") || name.contains("\0")) {
            throw new GradleException("非法JAR条目：" + name);
        }
        for (String segment : name.split("/")) {
            if ("..".equals(segment) || ".".equals(segment)) {
                throw new GradleException("非法JAR条目：" + name);
            }
        }
    }

    private static void validateForbiddenEntry(String name) {
        String normalized = normalizeClassEntry(name);

        for (String prefix : FORBIDDEN_PREFIXES) {
            if (normalized.startsWith(prefix)) {
                throw new GradleException("插件不允许打包宿主框架类：" + name);
            }
        }
        String fileName = normalized.substring(normalized.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (FORBIDDEN_FILES.contains(fileName) || normalized.startsWith(".quyvera/keys/")) {
            throw new GradleException("插件JAR中包含敏感密钥文件：" + name);
        }
    }

    private static String normalizeClassEntry(String name) {
        String prefix = "META-INF/versions/";
        if (!name.startsWith(prefix)) {
            return name;
        }
        int separator = name.indexOf('/', prefix.length());
        if (separator < 0) {
            return name;
        }
        return name.substring(separator + 1);
    }

    private static void validateManifest(JarFile jarFile, Path manifestFile) throws IOException {
        JarEntry entry = jarFile.getJarEntry(QypConstants.PLUGIN_MANIFEST_FILE);
        if (entry == null || entry.isDirectory()) {
            throw new GradleException("插件JAR缺少运行时描述文件");
        }
        int maximumSize = Math.toIntExact(QypConstants.MAX_MANIFEST_SIZE);
        byte[] actual;
        try (InputStream input = jarFile.getInputStream(entry)) {
            actual = input.readNBytes(maximumSize + 1);
        }
        byte[] expected;
        try (InputStream input = Files.newInputStream(manifestFile)) {
            expected = input.readNBytes(maximumSize + 1);
        }
        if (actual.length > maximumSize || expected.length > maximumSize) {
            throw new GradleException("插件描述文件超过大小限制");
        }
        if (!Arrays.equals(actual, expected)) {
            throw new GradleException("JAR内部描述文件与生成的描述文件不一致");
        }
    }

    private static void validateClass(JarFile jarFile, String className) {
        if (className == null || className.isBlank()) {
            throw new GradleException("插件类名称不能为空");
        }
        String entryName = className.replace('.', '/') + ".class";
        JarEntry entry = jarFile.getJarEntry(entryName);
        if (entry == null || entry.isDirectory()) {
            throw new GradleException("插件JAR缺少指定类：" + className);
        }
    }
}