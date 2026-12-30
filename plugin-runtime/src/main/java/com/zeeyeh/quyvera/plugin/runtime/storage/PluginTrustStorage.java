package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginTrustProvider;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.PublicKey;
import java.util.Objects;

/**
 * 插件可信签名公钥持久化存储。
 * @author Qinloren
 * @date 2026/12/30 18:36
 */
public final class PluginTrustStorage implements PluginTrustProvider {

    private final Path trustDirectory;
    private final PluginKeyCodec keyCodec;

    public PluginTrustStorage(Path rootDirectory, PluginKeyCodec keyCodec) throws IOException {Path securityDirectory = StorageFileUtil.initializeDirectory(rootDirectory.resolve(PluginStorageConstants.SECURITY_DIRECTORY));
        this.trustDirectory = StorageFileUtil.initializeDirectory(securityDirectory.resolve(PluginStorageConstants.TRUST_DIRECTORY));
        this.keyCodec = Objects.requireNonNull(keyCodec);
    }

    /**
     * 注册插件可信签名公钥。
     */
    public synchronized void register(String pluginId, String keyId, int signatureVersion, PublicKey publicKey) throws IOException {
        Objects.requireNonNull(publicKey, "插件签名公钥不能为空");
        Path target = resolve(pluginId, keyId);
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalStateException("插件签名公钥已经存在");
        }
        String encoded = keyCodec.encode(publicKey);
        keyCodec.decodePublicKey(encoded, signatureVersion);
        String content = signatureVersion + "\n" + encoded;
        byte[] data = content.getBytes(StandardCharsets.UTF_8);
        if (data.length > PluginStorageConstants.MAX_PUBLIC_KEY_SIZE) {
            throw new IOException("插件签名公钥文件超过大小限制");
        }
        StorageFileUtil.writeAtomically(target, data);
    }

    /**
     * 判断指定插件的可信签名公钥是否存在。
     */
    public synchronized boolean contains(String pluginId, String keyId) {
        return Files.isRegularFile(resolve(pluginId, keyId), LinkOption.NOFOLLOW_LINKS);
    }

    /**
     * 移除指定插件的可信签名公钥。
     */
    public synchronized boolean unregister(String pluginId, String keyId) throws IOException {
        Path target = resolve(pluginId, keyId);
        if (Files.notExists(target, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("插件签名公钥存储路径不合法");
        }
        return Files.deleteIfExists(target);
    }

    @Override
    public synchronized PublicKey resolveTrustedKey(String pluginId, String keyId) {
        Path target = resolve(pluginId, keyId);
        if (Files.notExists(target, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }
        try {
            return readPublicKey(target);
        } catch (IOException e) {
            throw new UncheckedIOException("读取插件可信签名公钥失败", e);
        }
    }

    private PublicKey readPublicKey(Path file) throws IOException {
        byte[] data = StorageFileUtil.readBytes(file, PluginStorageConstants.MAX_PUBLIC_KEY_SIZE);
        String content = new String(data, StandardCharsets.UTF_8);
        String[] lines = content.split("\n", -1);
        if (lines.length != 2) {
            throw new IOException("插件签名公钥存储格式不正确");
        }
        try {
            int signatureVersion = Integer.parseInt(lines[0]);
            return keyCodec.decodePublicKey(lines[1], signatureVersion);
        } catch (IllegalArgumentException e) {
            throw new IOException("插件签名公钥解析失败", e);
        }
    }

    private Path resolve(String pluginId, String keyId) {
        String identity = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        return trustDirectory.resolve(
                identity + PluginStorageConstants.PUBLIC_KEY_SUFFIX
        );
    }
}