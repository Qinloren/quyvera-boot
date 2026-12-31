package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginTrustProvider;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.io.IOException;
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
     *
     * @param pluginId 插件ID
     * @param keyId 公钥ID
     * @param signatureVersion 签名协议版本
     * @param publicKey 签名公钥
     * @throws IOException 公钥文件保存失败
     */
    public synchronized void register(String pluginId, String keyId, int signatureVersion, PublicKey publicKey) throws IOException {
        Objects.requireNonNull(publicKey, "插件签名公钥不能为空");
        Path target = resolve(pluginId, keyId);
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_ALREADY_EXISTS);
        }
        String encoded = keyCodec.encode(publicKey);
        keyCodec.decodePublicKey(encoded, signatureVersion);
        String content = signatureVersion + "\n" + encoded;
        byte[] data = content.getBytes(StandardCharsets.UTF_8);
        if (data.length > PluginStorageConstants.MAX_PUBLIC_KEY_SIZE) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_SIZE_EXCEEDED);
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
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_FILE_INVALID);
        }
        return Files.deleteIfExists(target);
    }

    @Override
    public synchronized PublicKey resolveTrustedKey(String pluginId, String keyId) {
        Path target = resolve(pluginId, keyId);
        if (Files.notExists(target, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }
        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_FILE_INVALID);
        }
        try {
            return readPublicKey(target);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_READ_FAILED, e);
        }
    }

    private PublicKey readPublicKey(Path file) throws IOException {
        byte[] data = StorageFileUtil.readBytes(file, PluginStorageConstants.MAX_PUBLIC_KEY_SIZE);
        String content = new String(data, StandardCharsets.UTF_8);
        String[] lines = content.split("\n", -1);
        if (lines.length != 2 || lines[1].isBlank()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_FORMAT_INVALID);
        }
        int signatureVersion;
        try {
            signatureVersion = Integer.parseInt(lines[0]);
        } catch (NumberFormatException e) {
            throw new PluginRuntimeException(
                    PluginRuntimeErrorCode.TRUSTED_KEY_VERSION_INVALID, e);
        }
        if (signatureVersion <= 0) {
            throw new PluginRuntimeException(
                    PluginRuntimeErrorCode.TRUSTED_KEY_VERSION_INVALID);
        }
        try {
            return keyCodec.decodePublicKey(lines[1], signatureVersion);
        } catch (QypPackageException | IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_DECODE_FAILED, e);
        }
    }

    private Path resolve(String pluginId, String keyId) {
        String identity = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        return trustDirectory.resolve(
                identity + PluginStorageConstants.PUBLIC_KEY_SUFFIX
        );
    }
}