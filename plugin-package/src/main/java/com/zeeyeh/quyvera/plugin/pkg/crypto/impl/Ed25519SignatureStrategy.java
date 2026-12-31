package com.zeeyeh.quyvera.plugin.pkg.crypto.impl;

import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.SignatureStrategy;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import java.security.*;
import java.security.interfaces.EdECKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/12/30 15:23
 */
public class Ed25519SignatureStrategy implements SignatureStrategy {

    private static final int VERSION = 1;
    private static final String ALGORITHM = "Ed25519";
    private static final int SIGNATURE_BYTES = 64;

    @Override
    public int getVersion() {
        return VERSION;
    }

    @Override
    public KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITHM);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.SIGNING_KEY_PAIR_GENERATION_FAILED, e);
        }
    }

    @Override
    public byte[] sign(byte[] data, PrivateKey privateKey) {
        Objects.requireNonNull(data, "数据不能为空");
        validateKey(privateKey);

        try {
            Signature signature = Signature.getInstance(ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data);
            return signature.sign();
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.SIGNATURE_FAILED, "插件签名失败", e);
        }
    }

    @Override
    public boolean verify(byte[] data, byte[] signature, PublicKey publicKey) {
        Objects.requireNonNull(data, "数据不能为空");
        validateKey(publicKey);
        if (signature == null || signature.length != SIGNATURE_BYTES) {
            return false;
        }
        try {
            Signature verifier = Signature.getInstance(ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(data);
            return verifier.verify(signature);
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.SIGNATURE_VERIFICATION_FAILED, e);
        }
    }

    @Override
    public PrivateKey decodePrivateKey(byte[] encoded) {
        Objects.requireNonNull(encoded, "私钥数据不能为空");
        try {
            KeyFactory factory = KeyFactory.getInstance(ALGORITHM);
            return factory.generatePrivate(new PKCS8EncodedKeySpec(encoded));
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.SIGNING_PRIVATE_KEY_INVALID, e);
        }
    }

    @Override
    public PublicKey decodePublicKey(byte[] encoded) {
        Objects.requireNonNull(encoded, "公钥数据不能为空");
        try {
            KeyFactory factory = KeyFactory.getInstance(ALGORITHM);
            return factory.generatePublic(new X509EncodedKeySpec(encoded));
        } catch (GeneralSecurityException e) {
            throw new QypPackageException(QypErrorCode.SIGNING_PUBLIC_KEY_INVALID, e);
        }
    }

    private void validateKey(Key key) {
        if (key == null) {
            throw new QypPackageException(QypErrorCode.INVALID_KEY);
        }
        if (!(key instanceof EdECKey edKey) || !ALGORITHM.equalsIgnoreCase(edKey.getParams().getName())) {
            throw new QypPackageException(QypErrorCode.SIGNING_KEY_ALGORITHM_INVALID);
        }
    }
}
