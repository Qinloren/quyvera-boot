package com.zeeyeh.quyvera.plugin.pkg.crypto;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import javax.crypto.SecretKey;
import java.security.Key;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;

/**
 * 插件密钥编码与解析器。
 * @author Qinloren
 * @date 2026/12/30 15:36
 */
public final class PluginKeyCodec {

    private final CryptoRegistry cryptoRegistry;

    public PluginKeyCodec(CryptoRegistry cryptoRegistry) {
        this.cryptoRegistry = cryptoRegistry;
    }

    /**
     * 将密钥编码为Base64字符串
     * @param key 密钥
     * @return Base64字符串
     */
    public String encode(Key key) {
        Objects.requireNonNull(key, "密钥不能为空");
        byte[] encoded = key.getEncoded();
        if (encoded == null || encoded.length == 0) {
            throw new QypPackageException(QypErrorCode.KEY_EXPORT_UNSUPPORTED);
        }
        try {
            return Base64.getEncoder().encodeToString(encoded);
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    /**
     * 解析插件加密密钥。
     */
    public SecretKey decodeEncryptionKey(String value, int version) {
        byte[] encoded = decode(value);
        try {
            return cryptoRegistry.getEncryption(version).decodeKey(encoded);
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    /**
     * 解析插件签名私钥。
     */
    public PrivateKey decodePrivateKey(String value, int version) {
        byte[] encoded = decode(value);
        try {
            return cryptoRegistry.getSignature(version).decodePrivateKey(encoded);
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    /**
     * 解析插件签名公钥。
     */
    public PublicKey decodePublicKey(String value, int version) {
        byte[] encoded = decode(value);
        try {
            return cryptoRegistry.getSignature(version).decodePublicKey(encoded);
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    private byte[] decode(String value) {
        if (value == null || value.isBlank()) {
            throw new QypPackageException(QypErrorCode.KEY_ENCODED_EMPTY);
        }
        if (value.length() > QypConstants.MAX_ENCODED_KEY_LENGTH) {
            throw new QypPackageException(QypErrorCode.KEY_ENCODED_SIZE_EXCEEDED);
        }
        try {
            return Base64.getDecoder().decode(value.strip());
        } catch (IllegalArgumentException e) {
            throw new QypPackageException(QypErrorCode.KEY_BASE64_INVALID, e);
        }
    }
}
