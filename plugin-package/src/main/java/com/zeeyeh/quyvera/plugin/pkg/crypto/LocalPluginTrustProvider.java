package com.zeeyeh.quyvera.plugin.pkg.crypto;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import java.security.PublicKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 本地插件签名信任提供器。
 * @author Qinloren
 * @date 2026/12/30 15:45
 */
public final class LocalPluginTrustProvider implements PluginTrustProvider {

    private final Map<KeyIdentity, PublicKey> trustedKeys = new ConcurrentHashMap<>();
    private static final Pattern ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");

    /**
     * 注册可信插件签名公钥。
     *
     * @param pluginId 插件Id
     * @param keyId    签名密钥Id
     * @param key      可信签名公钥
     */
    public void register(String pluginId, String keyId, PublicKey key) {
        if (key == null) {
            throw new QypPackageException(QypErrorCode.INVALID_KEY);
        }
        KeyIdentity identity = new KeyIdentity(pluginId, keyId);
        if (trustedKeys.putIfAbsent(identity, key) != null) {
            throw new QypPackageException(QypErrorCode.TRUSTED_KEY_ALREADY_REGISTERED);
        }
    }

    /**
     * 移除可信插件签名公钥。
     */
    public boolean unregister(String pluginId, String keyId) {
        return trustedKeys.remove(new KeyIdentity(pluginId, keyId)) != null;
    }

    /**
     * 判断插件签名公钥是否可信。
     */
    public boolean contains(String pluginId, String keyId) {
        return trustedKeys.containsKey(new KeyIdentity(pluginId, keyId));
    }

    @Override
    public PublicKey resolveTrustedKey(String pluginId, String keyId) {
        return trustedKeys.get(new KeyIdentity(pluginId, keyId));
    }

    /**
     * 清空可信插件签名公钥。
     */
    public void clear() {
        trustedKeys.clear();
    }

    private record KeyIdentity(String pluginId, String keyId) {

        private KeyIdentity {
            validate(pluginId, "插件ID");
            validate(keyId, "签名密钥ID");
        }

        private static void validate(String value, String field) {
            if (value == null || !ID_PATTERN.matcher(value).matches()) {
                throw new QypPackageException(QypErrorCode.MANIFEST_ID_INVALID, field + "格式不合法");
            }
        }
    }
}