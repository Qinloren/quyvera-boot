package com.zeeyeh.quyvera.plugin.pkg.crypto;

import javax.crypto.SecretKey;

/**
 * 插件解密密钥提供器。
 * @author Qinloren
 * @date 2026/12/30 14:59
 */
@FunctionalInterface
public interface PluginKeyProvider {

    /**
     * 获取指定插件的解密密钥
     * @param pluginId 插件Id
     * @param version 插件版本
     * @param keyId 密钥Id
     * @return 插件解密密钥
     */
    SecretKey resolveKey(String pluginId, String version, String keyId);
}
