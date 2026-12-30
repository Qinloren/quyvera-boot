package com.zeeyeh.quyvera.plugin.gradle.extension;

import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;

/**
 * 插件加密配置。
 * @author Qinloren
 * @date 2026/12/30 16:12
 */
public abstract class EncryptionExtension {

    /**
     * 加密协议版本。
     */
    public abstract Property<Integer> getCryptoVersion();

    /**
     * 加密密钥标识。
     */
    public abstract Property<String> getKeyId();

    /**
     * 加密密钥文件。
     */
    public abstract RegularFileProperty getKeyFile();
}