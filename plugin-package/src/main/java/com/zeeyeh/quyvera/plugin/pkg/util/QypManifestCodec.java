package com.zeeyeh.quyvera.plugin.pkg.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypManifestValidator;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * QYP描述文件JSON编解码器。
 * @author Qinloren
 * @date 2026/12/30 15:58
 */
public final class QypManifestCodec {

    private final QypManifestValidator validator;

    public QypManifestCodec(QypManifestValidator validator) {
        this.validator = Objects.requireNonNull(validator);
    }

    /**
     * 将分发描述信息编码为JSON字节数据。
     */
    public byte[] encode(QypManifest manifest) {
        validator.validate(manifest);
        try {
            byte[] data = JSON.toJSONBytes(manifest);
            validateSize(data);
            return data;
        } catch (JSONException e) {
            throw new QypPackageException(QypErrorCode.MANIFEST_SERIALIZE_FAILED, e);
        }
    }

    /**
     * 解析原始描述文件。
     */
    public QypManifest decode(byte[] data) {
        validateSize(data);
        QypManifest manifest;
        try {
            String json = decodeUtf8(data);
            manifest = JSON.parseObject(json, QypManifest.class);
        } catch (JSONException | IllegalArgumentException e) {
            throw new QypPackageException(QypErrorCode.MANIFEST_PARSE_FAILED, e);
        }
        validator.validate(manifest);
        return manifest;
    }

    private String decodeUtf8(byte[] data) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(data))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new QypPackageException(QypErrorCode.MANIFEST_ENCODING_INVALID, e);
        }
    }

    private void validateSize(byte[] data) {
        if (data == null || data.length == 0) {
            throw new QypPackageException(QypErrorCode.MANIFEST_EMPTY);
        }
        if (data.length > QypConstants.MAX_MANIFEST_SIZE) {
            throw new QypPackageException(QypErrorCode.MANIFEST_SIZE_EXCEEDED);
        }
    }
}