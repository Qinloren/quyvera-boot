package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyProvider;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import javax.crypto.SecretKey;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.Objects;

/**
 * 插件独立解密密钥持久化存储。
 * @author Qinloren
 * @date 2026/12/30 18:34
 */
public final class PluginKeyStorage implements PluginKeyProvider, AutoCloseable {

    private final Path storageFile;
    private final char[] password;
    private boolean closed;

    public PluginKeyStorage(Path rootDirectory, char[] password) throws IOException {
        validatePassword(password);
        Path securityDirectory = StorageFileUtil.initializeDirectory(rootDirectory.resolve(PluginStorageConstants.SECURITY_DIRECTORY));
        this.storageFile = securityDirectory.resolve(PluginStorageConstants.ENCRYPTION_KEYSTORE_FILE);
        this.password = password.clone();
        try {
            initialize();
        } catch (IOException | RuntimeException e) {
            Arrays.fill(this.password, '\0');
            throw e;
        }
    }

    /**
     * 注册指定插件的解密密钥。
     */
    public synchronized void register(String pluginId, String keyId, SecretKey key) throws IOException {
        ensureOpen();
        Objects.requireNonNull(key, "插件解密密钥不能为空");
        String alias = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        KeyStore keyStore = load();
        try {
            if (keyStore.containsAlias(alias)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.ENCRYPTION_KEY_ALREADY_EXISTS);
            }
            keyStore.setKeyEntry(alias, key, password, null);
            save(keyStore);
        } catch (GeneralSecurityException e) {
            throw new IOException("保存插件解密密钥失败", e);
        }
    }

    /**
     * 判断插件解密密钥是否存在。
     */
    public synchronized boolean contains(String pluginId, String keyId) throws IOException {
        ensureOpen();
        String alias = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        try {
            return load().containsAlias(alias);
        } catch (GeneralSecurityException e) {
            throw new IOException("查询插件解密密钥失败", e);
        }
    }

    /**
     * 移除指定插件的解密密钥。
     */
    public synchronized boolean unregister(String pluginId, String keyId) throws IOException {
        ensureOpen();
        String alias = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        KeyStore keyStore = load();
        try {
            if (!keyStore.containsAlias(alias)) {
                return false;
            }
            keyStore.deleteEntry(alias);
            save(keyStore);
            return true;
        } catch (GeneralSecurityException e) {
            throw new IOException("移除插件解密密钥失败", e);
        }
    }

    @Override
    public synchronized SecretKey resolveKey(String pluginId, String version, String keyId) {
        ensureOpen();
        String alias = StorageFileUtil.createKeyIdentity(pluginId, keyId);
        try {
            Key key = load().getKey(alias, password);
            if (key == null) {
                return null;
            }
            if (!(key instanceof SecretKey secretKey)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.ENCRYPTION_KEY_TYPE_MISMATCH);
            }
            return secretKey;
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.ENCRYPTION_KEY_READ_FAILED, e);
        } catch (GeneralSecurityException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.ENCRYPTION_KEY_RECOVERY_FAILED, e);
        }
    }

    /**
     * 关闭当前密钥存储并清理密码数组。
     */
    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        Arrays.fill(password, '\0');
        closed = true;
    }

    private void initialize() throws IOException {
        if (Files.notExists(storageFile, LinkOption.NOFOLLOW_LINKS)) {
            createEmptyStorage();
        } else {
            load();
        }
    }

    private void createEmptyStorage() throws IOException {
        try {
            KeyStore keyStore = KeyStore.getInstance(PluginStorageConstants.KEYSTORE_TYPE);
            keyStore.load(null, password);
            save(keyStore);
        } catch (GeneralSecurityException e) {
            throw new IOException("初始化插件密钥库失败", e);
        }
    }

    private KeyStore load() throws IOException {
        byte[] data = StorageFileUtil.readBytes(storageFile, PluginStorageConstants.MAX_KEYSTORE_SIZE);
        try (InputStream input = new ByteArrayInputStream(data)) {
            KeyStore keyStore = KeyStore.getInstance(PluginStorageConstants.KEYSTORE_TYPE);
            keyStore.load(input, password);
            return keyStore;
        } catch (GeneralSecurityException e) {
            throw new IOException("插件密钥库读取失败", e);
        } finally {
            Arrays.fill(data, (byte) 0);
        }
    }

    private void save(KeyStore keyStore) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            keyStore.store(output, password);
        } catch (GeneralSecurityException e) {
            throw new IOException("插件密钥库持久化失败", e);
        }
        if (output.size() > PluginStorageConstants.MAX_KEYSTORE_SIZE) {
            throw new IOException("插件密钥库大小超过限制");
        }
        byte[] data = output.toByteArray();
        try {
            StorageFileUtil.writeAtomically(storageFile, data);
        } finally {
            Arrays.fill(data, (byte) 0);
        }
    }

    private void validatePassword(char[] value) {
        if (value == null || value.length == 0) {
            throw new IllegalArgumentException("插件密钥库密码不能为空");
        }
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("插件密钥存储已经关闭");
        }
    }
}