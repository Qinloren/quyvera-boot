package com.zeeyeh.quyvera.plugin.pkg.crypto.strategy;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

/**
 * 插件数字签名策略。
 * @author Qinloren
 * @date 2026/12/30 15:07
 */
public interface SignatureStrategy {

    /**
     * 获取加密协议版本
     * @return 协议版本
     */
    int getVersion();

    /**
     * 生成密钥对
     * @return 密钥对
     */
    KeyPair generateKeyPair();

    /**
     * 生成数字签名
     * @param data 原数据
     * @param privateKey 私钥
     * @return 数字签名
     */
    byte[] sign(byte[] data, PrivateKey privateKey);

    /**
     * 验证数字签名
     * @param data 原数据
     * @param signature 数字签名
     * @param publicKey 公钥
     * @return 验证结果
     */
    boolean verify(byte[] data, byte[] signature, PublicKey publicKey);

    /**
     * 从编码数据恢复签名私钥。
     */
    PrivateKey decodePrivateKey(byte[] encoded);

    /**
     * 从编码数据恢复签名公钥。
     */
    PublicKey decodePublicKey(byte[] encoded);
}
