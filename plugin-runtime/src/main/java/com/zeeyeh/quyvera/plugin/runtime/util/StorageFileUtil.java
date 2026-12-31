package com.zeeyeh.quyvera.plugin.runtime.util;

import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 插件持久化存储文件工具。
 * @author Qinloren
 * @date 2026/12/30 18:29
 */
public final class StorageFileUtil {

    private static final Pattern ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");
    private StorageFileUtil() {
    }

    /**
     * 创建并检查存储目录。
     */
    public static Path initializeDirectory(Path directory) throws IOException {
        Path target = directory.toAbsolutePath().normalize();
        Files.createDirectories(target);
        if (!Files.isDirectory(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("插件存储路径不是普通目录：" + target);
        }
        return target;
    }

    /**
     * 校验插件或密钥标识。
     */
    public static void validateId(String value, String field) {
        if (value == null || !ID_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(field + "格式不合法");
        }
    }

    /**
     * 创建插件密钥的独立存储索引。
     */
    public static String createKeyIdentity(String pluginId, String keyId) {
        validateId(pluginId, "插件ID");
        validateId(keyId, "密钥ID");
        String identity = pluginId + ":" + keyId;
        return DigestUtil.sha256Hex(identity.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 在限制范围内读取文件。
     */
    public static byte[] readBytes(Path file, long maximumSize) throws IOException {
        if (maximumSize <= 0 || maximumSize >= Integer.MAX_VALUE) {
            throw new IllegalArgumentException("文件读取限制不合法");
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("存储文件不存在或不是普通文件：" + file);
        }
        try (InputStream input = Files.newInputStream(file)) {
            byte[] data = input.readNBytes(Math.toIntExact(maximumSize + 1));
            if (data.length > maximumSize) {
                throw new IOException("存储文件大小超过限制：" + file);
            }
            return data;
        }
    }

    /**
     * 原子替换持久化存储文件。
     */
    public static void writeAtomically(Path file, byte[] data) throws IOException {
        Objects.requireNonNull(data, "存储数据不能为空");
        writeAtomically(file, output -> output.write(data));
    }

    /**
     * 通过输出流写入临时文件并原子替换目标文件。
     */

    public static void writeAtomically(Path file, OutputWriter writer) throws IOException {
        Path target = file.toAbsolutePath().normalize();
        initializeDirectory(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), ".quyvera-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                writer.write(output);
            }
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException | Error failure) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException | RuntimeException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }


    /**
     * 存储文件输出流写入器。
     */
    @FunctionalInterface
    public interface OutputWriter {
        void write(OutputStream output) throws IOException;
    }
}