package com.zeeyeh.quyvera.plugin.pkg.model;

/**
 * QYP加密文件描述信息。
 * @param file 文件名称
 * @param cryptoVersion 协议版本
 * @param keyId 密钥Id
 * @param sha256 文件SHA-256值
 * @param size 文件大小
 * @author Qinloren
 * @date 2026/12/30 14:50
 */
public record QypPayload (String file, int cryptoVersion, String keyId, String sha256, long size) {

}
