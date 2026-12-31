package com.zeeyeh.quyvera.plugin.gradle.util;

import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import org.gradle.api.GradleException;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.Key;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Set;

/**
 * 插件密钥文件处理工具。
 * @author Qinloren
 * @date 2026/12/30 16:14
 */
public final class PluginKeyFileUtil {

    private static final int MAX_KEY_FILE_SIZE = 16 * 1024;

    private PluginKeyFileUtil() {
    }

    /**
     * 写入密钥文件，不允许覆盖已有文件。
     */
    public static void writeKey(Path file, Key key, PluginKeyCodec codec) {
        Path target = file.toAbsolutePath().normalize();
        byte[] encoded = codec.encode(key).getBytes(StandardCharsets.UTF_8);
        try {
            Files.createDirectories(target.getParent());
            writeNewFile(target, encoded);
        } catch (IOException e) {
            throw new GradleException("写入插件密钥文件失败：" + target, e);
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    /**
     * 读取插件加密密钥。
     */
    public static SecretKey readEncryptionKey(Path file, int version, PluginKeyCodec codec) {
        return codec.decodeEncryptionKey(readKey(file), version);
    }

    /**
     * 读取插件签名私钥。
     */
    public static PrivateKey readPrivateKey(Path file, int version, PluginKeyCodec codec) {
        return codec.decodePrivateKey(readKey(file), version);
    }

    /**
     * 读取插件签名公钥。
     */
    public static PublicKey readPublicKey(Path file, int version, PluginKeyCodec codec) {
        return codec.decodePublicKey(readKey(file), version);
    }

    private static void writeNewFile(Path file, byte[] data) throws IOException {
        boolean posix = Files.getFileStore(file.getParent()).supportsFileAttributeView(PosixFileAttributeView.class);
        FileChannel channel;
        if (posix) {
            channel = FileChannel.open(file, Set.of(StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE), PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        } else {
            channel = FileChannel.open(file, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        }
        try (channel) {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }
            channel.force(true);
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException | RuntimeException cleanup) {
                e.addSuppressed(cleanup);
            }
            throw e;
        }
    }

    private static String readKey(Path file) {
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new GradleException("插件密钥文件不存在: " + file);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new GradleException("插件密钥文件不是普通文件: " + file);
        }
        try (InputStream input = Files.newInputStream(file)) {
            byte[] data = input.readNBytes(MAX_KEY_FILE_SIZE + 1);
            try {
                if (data.length == 0) {
                    throw new GradleException("插件密钥文件为空: " + file);
                }
                if (data.length > MAX_KEY_FILE_SIZE) {
                    throw new GradleException("插件密钥文件超过大小限制: " + file);
                }
                String value = new String(data, StandardCharsets.UTF_8).strip();
                if (value.isEmpty()) {
                    throw new GradleException("插件密钥文件内容为空: " + file);
                }
                return value;
            } finally {
                Arrays.fill(data, (byte) 0);
            }
        } catch (IOException e) {
            throw new GradleException("读取插件密钥文件失败: " + file, e);
        }
    }
}