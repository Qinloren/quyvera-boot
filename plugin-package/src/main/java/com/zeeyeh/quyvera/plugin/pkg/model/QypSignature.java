package com.zeeyeh.quyvera.plugin.pkg.model;

/**
 * QYP数字签名描述信息。
 * @param cryptoVersion 协议版本
 * @param keyId 密钥Id
 * @param file 文件名称
 * @author Qinloren
 * @date 2026/12/30 14:53
 */
public record QypSignature (int cryptoVersion, String keyId, String file)
{
}
