package com.zeeyeh.quyvera.plugin.pkg.crypto;

import javax.crypto.SecretKey;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本地插件解密密钥提供器。
 * @author Qinloren
 * @date 2026/12/30 15:40
 */
public final class LocalPluginKeyProvider implements PluginKeyProvider {

    private final Map<KeyIdentity, SecretKey> keys = new ConcurrentHashMap<>();

    /**
     * 注册插件解密密钥。
     *
     * @param pluginId 插件Id
     * @param keyId    密钥Id
     * @param key      解密密钥
     */
    public void register(String pluginId, String keyId, SecretKey key) {
        Objects.requireNonNull(key, "插件解密密钥不能为空");
        KeyIdentity identity = new KeyIdentity(pluginId, keyId);
        if (keys.putIfAbsent(identity, key) != null) {
            throw new IllegalArgumentException("插件解密密钥已注册");
        }
    }

    /**
     * 注销插件解密密钥。
     */
    public boolean unregister(String pluginId, String keyId) {
        return keys.remove(new KeyIdentity(pluginId, keyId)) != null;
    }

    /**
     * 判断指定插件的解密密钥是否存在。
     */
    public boolean contains(String pluginId, String keyId) {
        return keys.containsKey(new KeyIdentity(pluginId, keyId));
    }

    @Override
    public SecretKey resolveKey(String pluginId, String version, String keyId) {
        return keys.get(new KeyIdentity(pluginId, keyId));
    }

    /**
     * 清空已注册的解密密钥。
     */
    public void clear() {
        keys.clear();
    }

    private record KeyIdentity(String pluginId, String keyId) {
        private KeyIdentity {
            validate(pluginId, "插件ID");
            validate(keyId, "密钥ID");
        }
        private static void validate(String value, String field) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(field + "不能为空");
            }
        }
    }
}