package com.zeeyeh.quyvera.plugin.pkg.archive;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.EncryptionStrategy;
import com.zeeyeh.quyvera.plugin.pkg.crypto.strategy.SignatureStrategy;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.*;
import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;
import com.zeeyeh.quyvera.plugin.pkg.util.QypManifestCodec;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypEntryValidator;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypManifestValidator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * QYP插件分发包构建器。
 * @author Qinloren
 * @date 2026/12/30 16:01
 */
public final class QypPackageWriter {

    private final CryptoRegistry cryptoRegistry;
    private final QypManifestValidator validator;
    private final QypManifestCodec manifestCodec;
    private final QypArchiveWriter archiveWriter;

    public QypPackageWriter(CryptoRegistry cryptoRegistry) {
        this.cryptoRegistry = Objects.requireNonNull(cryptoRegistry);
        this.validator = new QypManifestValidator(cryptoRegistry);
        this.manifestCodec = new QypManifestCodec(validator);
        this.archiveWriter = new QypArchiveWriter();
    }

    /**
     * 构建完整的QYP分发包。
     *
     * @param request 插件包构建参数
     * @return 最终生成的分发描述信息
     */
    public QypManifest write(QypBuildRequest request) {
        Objects.requireNonNull(request, "构建参数不能为空");
        validateRequest(request);
        Map<String, byte[]> resources = request.resources();
        byte[] payload = encryptJar(request);
        QypManifest manifest = createManifest(request, payload, resources);
        byte[] manifestBytes = manifestCodec.encode(manifest);
        byte[] signature = signManifest(request, manifestBytes);
        QypArchive archive = createArchive(manifestBytes, payload, signature, resources);
        archiveWriter.write(request.outputFile(), archive);
        return manifest;
    }

    private void validateRequest(QypBuildRequest request) {
        validator.validatePlugin(request.plugin());
        validator.validateId(request.encryptionKeyId(), "加密密钥ID");
        validator.validateId(request.signingKeyId(), "签名密钥ID");
        cryptoRegistry.getEncryption(request.encryptionVersion());
        cryptoRegistry.getSignature(request.signatureVersion());
        request.resources().forEach((name, data) -> {
            if (!QypEntryValidator.isResource(name)) {
                throw new QypPackageException(QypErrorCode.ENTRY_UNSUPPORTED, "不支持的插件资源: " + name);
            }
            QypEntryValidator.validateSize(name, data.length);
        });
    }

    private byte[] encryptJar(QypBuildRequest request) {
        EncryptionStrategy strategy = cryptoRegistry.getEncryption(request.encryptionVersion());
        byte[] plaintext = readJar(request.jarFile());
        try {
            return strategy.encrypt(plaintext, request.encryptionKey());
        } finally {
            Arrays.fill(plaintext, (byte) 0);
        }
    }

    private QypManifest createManifest(QypBuildRequest request, byte[] payload, Map<String, byte[]> resources) {
        QypPayload payloadInfo = new QypPayload(QypConstants.PAYLOAD_FILE, request.encryptionVersion(), request.encryptionKeyId(), DigestUtil.sha256Hex(payload), payload.length);
        QypSignature signatureInfo = new QypSignature(request.signatureVersion(), request.signingKeyId(), QypConstants.SIGNATURE_FILE);
        Map<String, String> resourceDigests = new LinkedHashMap<>();
        resources.forEach((name, data) -> resourceDigests.put(name, DigestUtil.sha256Hex(data)));
        return new QypManifest(QypConstants.FORMAT_VERSION, request.plugin(), payloadInfo, signatureInfo, resourceDigests);
    }

    private byte[] signManifest(QypBuildRequest request, byte[] manifestBytes) {
        SignatureStrategy strategy = cryptoRegistry.getSignature(request.signatureVersion());
        return strategy.sign(manifestBytes, request.signingKey());
    }

    private QypArchive createArchive(byte[] manifest, byte[] payload, byte[] signature, Map<String, byte[]> resources) {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put(QypConstants.MANIFEST_FILE, manifest);
        entries.put(QypConstants.PAYLOAD_FILE, payload);
        entries.put(QypConstants.SIGNATURE_FILE, signature);
        entries.putAll(resources);
        return new QypArchive(entries);
    }

    private byte[] readJar(Path file) {
        Objects.requireNonNull(file, "插件JAR路径不能为空");
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new QypPackageException(QypErrorCode.JAR_FILE_NOT_FOUND);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new QypPackageException(QypErrorCode.JAR_FILE_INVALID);
        }
        try (InputStream input = Files.newInputStream(file)) {
            int maximumSize = Math.toIntExact(QypConstants.MAX_JAR_SIZE);
            byte[] data = input.readNBytes(maximumSize + 1);
            if (data.length == 0) {
                throw new QypPackageException(QypErrorCode.JAR_FILE_EMPTY);
            }
            if (data.length > maximumSize) {
                Arrays.fill(data, (byte) 0);
                throw new QypPackageException(QypErrorCode.JAR_FILE_SIZE_EXCEEDED);
            }
            return data;
        } catch (IOException e) {
            throw new QypPackageException(QypErrorCode.JAR_FILE_READ_FAILED, e);
        }
    }
}