package com.zeeyeh.quyvera.plugin.pkg.crypto;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;

import javax.crypto.SecretKey;
import java.security.KeyPair;

/**
 * 插件密钥生成器。
 * @author Qinloren
 * @date 2026/12/30 15:30
 */
public final class PluginKeyGenerator {

    private final CryptoRegistry cryptoRegistry;

    public PluginKeyGenerator(CryptoRegistry cryptoRegistry) {
        this.cryptoRegistry = cryptoRegistry;
    }

    /**
     * 生成默认协议版本的加密密钥
     * @return 加密密钥
     */
    public SecretKey generateEncryptionKey() {
        return generateEncryptionKey(QypConstants.DEFAULT_ENCRYPTION_VERSION);
    }

    /**
     * 生成指定协议版本的加密密钥
     * @param version 协议版本
     * @return 加密密钥
     */
    public SecretKey generateEncryptionKey(int version) {
        return cryptoRegistry.getEncryption(version).generateKey();
    }

    /**
     * 生成默认协议版本的签名密钥对
     * @return 签名密钥对
     */
    public KeyPair generateSigningKeyPair() {
        return cryptoRegistry.getSignature(QypConstants.DEFAULT_SIGNATURE_VERSION).generateKeyPair();
    }

    /**
     * 生成指定协议版本的签名密钥对
     * @param version 协议版本
     * @return 签名密钥对
     */
    public KeyPair generateSigningKeyPair(int version) {
        return cryptoRegistry.getSignature(version).generateKeyPair();
    }
}
