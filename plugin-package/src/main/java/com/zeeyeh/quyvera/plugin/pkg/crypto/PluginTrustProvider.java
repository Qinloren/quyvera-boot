package com.zeeyeh.quyvera.plugin.pkg.crypto;

import java.security.PublicKey;

/**
 * 插件签名信任提供器。
 * @author Qinloren
 * @date 2026/12/30 15:00
 */
@FunctionalInterface
public interface PluginTrustProvider {

    /**
     * 获取指定插件的可信签名公钥
     * @param pluginId 插件Id
     * @param keyId 密钥Id
     * @return 可信签名公钥
     */
    PublicKey resolveTrustedKey(String pluginId, String keyId);
}
