package com.zeeyeh.quyvera.plugin.pkg.validation;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import com.zeeyeh.quyvera.plugin.pkg.model.QypPayload;
import com.zeeyeh.quyvera.plugin.pkg.model.QypSignature;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * QYP分发描述文件校验器。
 * @author Qinloren
 * @date 2026/12/30 15:56
 */
public final class QypManifestValidator {

    private static final Pattern ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");
    private static final Pattern DIGEST_PATTERN = Pattern.compile("[0-9a-f]{64}");
    private static final Pattern CLASS_PATTERN = Pattern.compile("[a-zA-Z_$][a-zA-Z0-9_$]*(\\.[a-zA-Z_$][a-zA-Z0-9_$]*)+");
    private final CryptoRegistry cryptoRegistry;

    public QypManifestValidator(CryptoRegistry cryptoRegistry) {
        this.cryptoRegistry = Objects.requireNonNull(cryptoRegistry);
    }

    /**
     * 校验完整分发描述信息。
     */
    public void validate(QypManifest manifest) {
        if (manifest == null) {
            throw invalid("插件分发描述信息不能为空");
        }
        if (manifest.formatVersion() != QypConstants.FORMAT_VERSION) {
            throw new QypPackageException(
                    QypErrorCode.UNSUPPORTED_FORMAT_VERSION,
                    "不支持的QYP协议版本：" + manifest.formatVersion()
            );
        }
        validatePlugin(manifest.plugin());
        validatePayload(manifest.payload());
        validateSignature(manifest.signature());
        validateResources(manifest.resources());
    }

    /**
     * 校验插件基础元数据。
     */
    public void validatePlugin(PluginMeta plugin) {
        if (plugin == null) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PLUGIN_METADATA_INVALID, "插件元数据不能为空");
        }
        validateId(plugin.id(), "插件ID");
        requireText(plugin.name(), "插件名称", 128);
        requireText(plugin.version(), "插件版本", 64);
        requireText(plugin.apiVersion(), "插件API版本", 64);
        requireText(plugin.mainClass(), "插件主类", 512);
        if (!CLASS_PATTERN.matcher(plugin.mainClass()).matches()) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PLUGIN_METADATA_INVALID, "插件主类名称不合法");
        }
        if (plugin.description() != null && plugin.description().length() > 8192) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PLUGIN_METADATA_INVALID, "插件描述过长");
        }
        validateAuthors(plugin.authors());
    }

    /**
     * 校验加密载荷描述信息。
     */
    private void validatePayload(QypPayload payload) {
        if (payload == null) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PAYLOAD_INVALID, "插件加密载荷信息不能为空");
        }
        if (!QypConstants.PAYLOAD_FILE.equals(payload.file())) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PAYLOAD_INVALID, "插件载荷文件名称不正确");
        }
        validateId(payload.keyId(), "加密密钥ID");
        validateDigest(payload.sha256());
        if (payload.size() <= 0 || payload.size() > QypConstants.MAX_PAYLOAD_SIZE) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PAYLOAD_INVALID, "插件加密载荷大小不合法");
        }
        cryptoRegistry.getEncryption(payload.cryptoVersion());
    }

    /**
     * 校验数字签名描述信息。
     */
    private void validateSignature(QypSignature signature) {
        if (signature == null) {
            throw new QypPackageException(QypErrorCode.MANIFEST_SIGNATURE_INVALID, "插件签名信息不能为空");
        }
        if (!QypConstants.SIGNATURE_FILE.equals(signature.file())) {
            throw new QypPackageException(QypErrorCode.MANIFEST_SIGNATURE_INVALID, "插件签名文件名称不正确");
        }
        validateId(signature.keyId(), "签名密钥ID");
        cryptoRegistry.getSignature(signature.cryptoVersion());
    }

    /**
     * 校验附加资源描述信息。
     */
    private void validateResources(Map<String, String> resources) {
        if (resources == null) {
            throw new QypPackageException(QypErrorCode.MANIFEST_RESOURCES_INVALID, "附加资源信息不能为空");
        }
        resources.forEach((name, digest) -> {
            if (name == null || !QypEntryValidator.isResource(name)) {
                throw new QypPackageException(QypErrorCode.MANIFEST_RESOURCES_INVALID, "不支持的附加资源: " + name);
            }
            validateDigest(digest);
        });
    }

    private void validateAuthors(String[] authors) {
        if (authors == null || authors.length > 64) {
            throw new QypPackageException(QypErrorCode.MANIFEST_AUTHORS_INVALID);
        }
        for (String author : authors) {
            if (author == null || author.isBlank() || author.length() > 128) {
                throw new QypPackageException(QypErrorCode.MANIFEST_AUTHORS_INVALID, "插件作者为空或长度超出限制");
            }
        }
    }

    private void validateDigest(String digest) {
        if (digest == null || !DIGEST_PATTERN.matcher(digest).matches()) {
            throw new QypPackageException(QypErrorCode.MANIFEST_DIGEST_INVALID);
        }
    }

    public void validateId(String value, String field) {
        if (value == null || !ID_PATTERN.matcher(value).matches()) {
            throw new QypPackageException(QypErrorCode.MANIFEST_ID_INVALID, field + "格式不合法");
        }
    }

    private void requireText(String value, String field, int maximumLength) {
        if (value == null || value.isBlank() || value.length() > maximumLength) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PLUGIN_METADATA_INVALID, field + "为空或长度超出限制");
        }
    }

    private QypPackageException invalid(String message) {
        return new QypPackageException(QypErrorCode.INVALID_MANIFEST, message);
    }
}
