package com.zeeyeh.quyvera.plugin.pkg.crypto;

import com.zeeyeh.quyvera.plugin.pkg.crypto.impl.AesGcmEncryptionStrategy;
import com.zeeyeh.quyvera.plugin.pkg.crypto.impl.Ed25519SignatureStrategy;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.EncryptionStrategy;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.SignatureStrategy;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 插件加密策略注册中心。
 * @author Qinloren
 * @date 2026/12/30 15:27
 */
public final class CryptoRegistry {

    private final Map<Integer, EncryptionStrategy> encryptionStrategies;
    private final Map<Integer, SignatureStrategy> signatureStrategies;

    private CryptoRegistry(Map<Integer, EncryptionStrategy> encryptionStrategies, Map<Integer, SignatureStrategy> signatureStrategies) {
        this.encryptionStrategies = encryptionStrategies;
        this.signatureStrategies = signatureStrategies;
    }

    /**
     * 创建默认加密策略注册中心。
     * @return 默认注册中心
     */
    public static CryptoRegistry createDefault() {
        return builder()
                .registerEncryption(new AesGcmEncryptionStrategy())
                .registerSignature(new Ed25519SignatureStrategy())
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * 获取指定版本的加解密策略。
     */
    public EncryptionStrategy getEncryption(int version) {
        EncryptionStrategy strategy = encryptionStrategies.get(version);
        if (strategy == null) {
            throw new QypPackageException(QypErrorCode.UNSUPPORTED_ENCRYPTION_VERSION, "不支持的插件加密协议版本: " + version);
        }
        return strategy;
    }

    /**
     * 获取指定版本的数字签名策略。
     */
    public SignatureStrategy getSignature(int version) {
        SignatureStrategy strategy = signatureStrategies.get(version);
        if (strategy == null) {
            throw new QypPackageException(QypErrorCode.UNSUPPORTED_SIGNATURE_VERSION, "不支持的插件签名协议版本: " + version);
        }
        return strategy;
    }

    public boolean supportsEncryption(int version) {
        return encryptionStrategies.containsKey(version);
    }

    public boolean supportsSignature(int version) {
        return signatureStrategies.containsKey(version);
    }

    public static final class Builder {

        private final Map<Integer, EncryptionStrategy> encryptionStrategies = new HashMap<>();
        private final Map<Integer, SignatureStrategy> signatureStrategies = new HashMap<>();

        private Builder() {
        }

        public Builder registerEncryption(EncryptionStrategy strategy) {
            Objects.requireNonNull(strategy, "加解密策略不能为空");
            register(encryptionStrategies, strategy.getVersion(), strategy);
            return this;
        }

        public Builder registerSignature(SignatureStrategy strategy) {
            Objects.requireNonNull(strategy, "数字签名策略不能为空");
            register(signatureStrategies, strategy.getVersion(), strategy);
            return this;
        }

        public CryptoRegistry build() {
            return new CryptoRegistry(encryptionStrategies, signatureStrategies);
        }

        private <T> void register(Map<Integer, T> strategies, int version, T strategy) {
            if (version <= 0) {
                throw new IllegalArgumentException("密码学协议版本必须大于0");
            }
            if (strategies.putIfAbsent(version, strategy) != null) {
                throw new IllegalArgumentException(
                        "密码学协议版本已存在：" + version
                );
            }
        }
    }
}
