package com.zeeyeh.quyvera.plugin.gradle.extension;

import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;

/**
 * 插件数字签名配置。
 * @author Qinloren
 * @date 2026/12/30 16:12
 */
public abstract class SigningExtension {

    /**
     * 签名协议版本。
     */
    public abstract Property<Integer> getCryptoVersion();

    /**
     * 签名密钥标识。
     */
    public abstract Property<String> getKeyId();

    /**
     * 签名私钥文件。
     */
    public abstract RegularFileProperty getPrivateKeyFile();

    /**
     * 签名公钥文件。
     */
    public abstract RegularFileProperty getPublicKeyFile();
}