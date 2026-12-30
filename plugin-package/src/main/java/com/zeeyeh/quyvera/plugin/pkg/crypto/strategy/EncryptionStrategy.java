package com.zeeyeh.quyvera.plugin.pkg.crypto.strategy;

import javax.crypto.SecretKey;

/**
 * 插件解密策略
 * @author Qinloren
 * @date 2026/12/30 15:05
 */
public interface EncryptionStrategy {

    /**
     * 获取加密协议版本
     * @return 协议版本
     */
    int getVersion();

    /**
     * 生成密钥
     * @return 密钥
     */
    SecretKey generateKey();

    /**
     * 加密插件
     * @param plaintext 插件明文
     * @param key 密钥
     * @return 加密后插件
     */
    byte[] encrypt(byte[] plaintext, SecretKey key);

    /**
     * 解密插件
     * @param ciphertext 加密的插件
     * @param key 密钥
     * @return 解密后插件
     */
    byte[] decrypt(byte[] ciphertext, SecretKey key);

    /**
     * 从编码数据恢复加密密钥。
     * @param encoded 密钥编码数据
     * @return 加密密钥
     */
    SecretKey decodeKey(byte[] encoded);
}
