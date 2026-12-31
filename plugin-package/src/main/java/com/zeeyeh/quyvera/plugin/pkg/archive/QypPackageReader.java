package com.zeeyeh.quyvera.plugin.pkg.archive;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyProvider;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginTrustProvider;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.EncryptionStrategy;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.SignatureStrategy;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.*;
import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;
import com.zeeyeh.quyvera.plugin.pkg.util.QypManifestCodec;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypManifestValidator;

import javax.crypto.SecretKey;
import java.nio.file.Path;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * QYP插件分发包读取器。
 * @author Qinloren
 * @date 2026/12/30 16:02
 */
public final class QypPackageReader {

    private final CryptoRegistry cryptoRegistry;
    private final PluginKeyProvider keyProvider;
    private final PluginTrustProvider trustProvider;
    private final QypManifestCodec manifestCodec;
    private final QypArchiveReader archiveReader;

    public QypPackageReader(CryptoRegistry cryptoRegistry, PluginKeyProvider keyProvider, PluginTrustProvider trustProvider) {
        this.cryptoRegistry = Objects.requireNonNull(cryptoRegistry);
        this.keyProvider = Objects.requireNonNull(keyProvider);
        this.trustProvider = Objects.requireNonNull(trustProvider);
        QypManifestValidator validator = new QypManifestValidator(cryptoRegistry);
        this.manifestCodec = new QypManifestCodec(validator);
        this.archiveReader = new QypArchiveReader();
    }

    /**
     * 验证并读取插件分发包，在内存中完成解密。
     *
     * @param file 插件分发包路径
     * @return 已验证并解密的插件包内容
     */
    public QypPackageContent read(Path file) {
        VerifiedArchive verified = verifyArchive(file);
        QypManifest manifest = verified.manifest();
        QypArchive archive = verified.archive();
        byte[] jarBytes = decryptPayload(manifest, archive);
        try {
            validatePlaintext(jarBytes);
            return new QypPackageContent(manifest, jarBytes, archive.getResources());
        } finally {
            Arrays.fill(jarBytes, (byte) 0);
        }
    }

    /**
     * 仅验证分发包签名和完整性，不进行解密。
     *
     * @param file 插件分发包路径
     * @return 已通过验证的分发描述信息
     */
    public QypManifest verify(Path file) {
        return verifyArchive(file).manifest();
    }

    private VerifiedArchive verifyArchive(Path file) {
        QypArchive archive = archiveReader.read(file);
        byte[] manifestBytes = archive.getEntry(QypConstants.MANIFEST_FILE);
        QypManifest manifest = manifestCodec.decode(manifestBytes);
        verifySignature(manifest, manifestBytes, archive);
        verifyPayload(manifest, archive);
        verifyResources(manifest, archive);
        return new VerifiedArchive(manifest, archive);
    }

    /**
     * 验证分发描述文件的数字签名。
     */
    private void verifySignature(QypManifest manifest, byte[] manifestBytes, QypArchive archive) {
        QypSignature signature = manifest.signature();
        PublicKey publicKey = trustProvider.resolveTrustedKey(manifest.plugin().id(), signature.keyId());
        if (publicKey == null) {
            throw new QypPackageException(QypErrorCode.UNTRUSTED_SIGNER, "插件签名公钥不受信任");
        }
        SignatureStrategy strategy = cryptoRegistry.getSignature(
                signature.cryptoVersion()
        );
        byte[] signatureBytes = archive.getEntry(signature.file());
        if (!strategy.verify(manifestBytes, signatureBytes, publicKey)) {
            throw new QypPackageException(QypErrorCode.INVALID_SIGNATURE, "插件分发包数字签名无效");
        }
    }

    /**
     * 验证加密载荷的长度及摘要。
     */
    private void verifyPayload(QypManifest manifest, QypArchive archive) {
        QypPayload payload = manifest.payload();
        byte[] data = archive.getEntry(payload.file());
        if (data.length != payload.size()) {
            throw new QypPackageException(QypErrorCode.PAYLOAD_LENGTH_MISMATCH);
        }
        if (!DigestUtil.verifySha256(data, payload.sha256())) {
            throw new QypPackageException(QypErrorCode.PAYLOAD_DIGEST_MISMATCH);
        }
    }

    /**
     * 验证所有附加资源。
     */
    private void verifyResources(QypManifest manifest, QypArchive archive) {
        Map<String, String> declared = manifest.resources();
        Map<String, byte[]> actual = archive.getResources();
        if (!declared.keySet().equals(actual.keySet())) {
            throw new QypPackageException(QypErrorCode.RESOURCE_DECLARATION_MISMATCH);
        }
        declared.forEach((name, digest) -> {
            if (!DigestUtil.verifySha256(actual.get(name), digest)) {
                throw new QypPackageException(QypErrorCode.RESOURCE_DIGEST_MISMATCH, "插件附加资源摘要不匹配: " + name);
            }
        });
    }

    /**
     * 获取插件独立密钥并完成载荷解密。
     */
    private byte[] decryptPayload(QypManifest manifest, QypArchive archive) {
        QypPayload payload = manifest.payload();
        SecretKey key = keyProvider.resolveKey(manifest.plugin().id(), manifest.plugin().version(), payload.keyId());
        if (key == null) {
            throw new QypPackageException(QypErrorCode.KEY_NOT_FOUND, "未找到对应的插件解密密钥"
            );
        }
        EncryptionStrategy strategy = cryptoRegistry.getEncryption(payload.cryptoVersion());
        return strategy.decrypt(archive.getEntry(payload.file()), key);
    }

    private void validatePlaintext(byte[] data) {
        if (data.length == 0) {
            throw new QypPackageException(QypErrorCode.PLAINTEXT_EMPTY);
        }
        if (data.length > QypConstants.MAX_JAR_SIZE) {
            throw new QypPackageException(QypErrorCode.PLAINTEXT_SIZE_EXCEEDED);
        }
    }

    private record VerifiedArchive(QypManifest manifest, QypArchive archive
    ) {
    }
}