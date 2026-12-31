package com.zeeyeh.quyvera.plugin.pkg.crypto;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import javax.crypto.SecretKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 本地插件解密密钥提供器。
 * @author Qinloren
 * @date 2026/12/30 15:40
 */
public final class LocalPluginKeyProvider implements PluginKeyProvider {

    private final Map<KeyIdentity, SecretKey> keys = new ConcurrentHashMap<>();
    private static final Pattern ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");

    /**
     * 注册插件解密密钥。
     *
     * @param pluginId 插件Id
     * @param keyId    密钥Id
     * @param key      解密密钥
     */
    public void register(String pluginId, String keyId, SecretKey key) {
        if (key == null) {
            throw new QypPackageException(QypErrorCode.INVALID_KEY);
        }
        KeyIdentity identity = new KeyIdentity(pluginId, keyId);
        if (keys.putIfAbsent(identity, key) != null) {
            throw new QypPackageException(QypErrorCode.ENCRYPTION_KEY_ALREADY_REGISTERED);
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
            if (value == null || !ID_PATTERN.matcher(value).matches()) {
                throw new QypPackageException(QypErrorCode.MANIFEST_ID_INVALID, field + "格式不合法");
            }
        }
    }
}