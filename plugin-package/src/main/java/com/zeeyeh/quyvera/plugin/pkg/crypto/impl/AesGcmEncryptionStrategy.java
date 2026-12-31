package com.zeeyeh.quyvera.plugin.pkg.crypto.impl;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.EncryptionStrategy;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Objects;

/**
 * 插件载荷加解密策略。
 * @author Qinloren
 * @date 2026/12/30 15:09
 */
public final class AesGcmEncryptionStrategy implements EncryptionStrategy {

    private static final int VERSION = 1;
    private static final String KEY_ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int KEY_BITS = 256;
    private static final int KEY_BYTES = KEY_BITS / Byte.SIZE;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int TAG_BYTES = TAG_BITS / Byte.SIZE;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public int getVersion() {
        return VERSION;
    }

    @Override
    public SecretKey generateKey() {
        try {
            KeyGenerator generator = KeyGenerator.getInstance(KEY_ALGORITHM);
            generator.init(KEY_BITS, secureRandom);
            return generator.generateKey();
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.ENCRYPTION_KEY_GENERATION_FAILED, e);
        }
    }

    @Override
    public byte[] encrypt(byte[] plaintext, SecretKey key) {
        Objects.requireNonNull(plaintext, "数据不能为空");
        validateKey(key);
        validatePlaintext(plaintext);
        byte[] nonce = new byte[NONCE_BYTES];
        secureRandom.nextBytes(nonce);
        try {
            Cipher cipher = createCipher(Cipher.ENCRYPT_MODE, key, nonce);
            byte[] encrypted = cipher.doFinal(plaintext);
            byte[] result = new byte[NONCE_BYTES + encrypted.length];
            System.arraycopy(nonce, 0, result, 0, NONCE_BYTES);
            System.arraycopy(encrypted, 0, result, NONCE_BYTES, encrypted.length);
            return result;
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.ENCRYPTION_FAILED, "插件加密失败", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] ciphertext, SecretKey key) {
        Objects.requireNonNull(ciphertext, "数据不能为空");
        validateKey(key);
        validateCiphertext(ciphertext);
        byte[] nonce = Arrays.copyOfRange(ciphertext, 0, NONCE_BYTES);
        try {
            Cipher cipher = createCipher(Cipher.DECRYPT_MODE, key, nonce);
            return cipher.doFinal(ciphertext, NONCE_BYTES, ciphertext.length - NONCE_BYTES);
        } catch (AEADBadTagException e) {
            throw new QypPackageException(QypErrorCode.PAYLOAD_AUTHENTICATION_FAILED, e);
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.DECRYPTION_FAILED, e);
        }
    }

    @Override
    public SecretKey decodeKey(byte[] encoded) {
        if (encoded == null || encoded.length != KEY_BYTES) {
            throw new QypPackageException(QypErrorCode.ENCRYPTION_KEY_LENGTH_INVALID);
        }
        return new SecretKeySpec(encoded, KEY_ALGORITHM);
    }

    private Cipher createCipher(int mode, SecretKey key, byte[] nonce) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_BITS, nonce);
        cipher.init(mode, key, parameterSpec);
        return cipher;
    }

    private void validateKey(SecretKey key) {
        if (key == null) {
            throw new QypPackageException(QypErrorCode.INVALID_KEY);
        }
        if (!KEY_ALGORITHM.equalsIgnoreCase(key.getAlgorithm())) {
            throw new QypPackageException(QypErrorCode.ENCRYPTION_KEY_ALGORITHM_INVALID);
        }
        byte[] encoded = key.getEncoded();
        try {
            if (encoded == null) {
                throw new QypPackageException(QypErrorCode.KEY_EXPORT_UNSUPPORTED);
            }
            if (encoded.length != KEY_BYTES) {
                throw new QypPackageException(QypErrorCode.ENCRYPTION_KEY_LENGTH_INVALID);
            }
        } finally {
            if (encoded != null) {
                Arrays.fill(encoded, (byte) 0);
            }
        }
    }

    private void validatePlaintext(byte[] plaintext) {
        if (plaintext.length == 0) {
            throw new QypPackageException(QypErrorCode.PLAINTEXT_EMPTY);
        }
        if (plaintext.length > QypConstants.MAX_JAR_SIZE) {
            throw new QypPackageException(QypErrorCode.PLAINTEXT_SIZE_EXCEEDED);
        }
    }

    private void validateCiphertext(byte[] ciphertext) {
        if (ciphertext.length <= NONCE_BYTES + TAG_BYTES) {
            throw new QypPackageException(QypErrorCode.CIPHERTEXT_LENGTH_INVALID);
        }
        long maximumSize =
                QypConstants.MAX_JAR_SIZE + NONCE_BYTES + TAG_BYTES;
        if (ciphertext.length > maximumSize) {
            throw new QypPackageException(QypErrorCode.CIPHERTEXT_SIZE_EXCEEDED);
        }
    }
}
