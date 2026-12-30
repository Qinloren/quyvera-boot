package com.zeeyeh.quyvera.plugin.runtime.validation;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import java.util.Arrays;
import java.util.Objects;

/**
 * 插件内外元数据一致性校验器。
 * @author Qinloren
 * @date 2026/12/30 18:47
 */
public final class PluginMetadataValidator {

    private PluginMetadataValidator() {
    }

    /**
     * 校验QYP与JAR内部插件元数据是否一致。
     * @param outer 外层QYP插件元数据
     * @param inner 内部JAR插件元数据
     */
    public static void validate(PluginMeta outer, PluginMeta inner) {
        Objects.requireNonNull(outer, "外层插件元数据不能为空");
        Objects.requireNonNull(inner, "内部插件元数据不能为空");
        validateField("插件ID", outer.id(), inner.id());
        validateField("插件名称", outer.name(), inner.name());
        validateField("插件版本", outer.version(), inner.version());
        validateField("插件API版本", outer.apiVersion(), inner.apiVersion());
        validateField("插件主类", outer.mainClass(), inner.mainClass());
        validateField("插件描述", normalizeDescription(outer.description()), normalizeDescription(inner.description()));
        if (!Arrays.equals(outer.authors(), inner.authors())) {
            throw mismatch("插件作者");
        }
    }

    private static void validateField(String field, String outer, String inner) {
        if (!Objects.equals(outer, inner)) {
            throw mismatch(field);
        }
    }

    private static String normalizeDescription(String description) {
        return description == null ? "" : description;
    }

    private static QypPackageException mismatch(String field) {
        return new QypPackageException(QypErrorCode.METADATA_MISMATCH, "QYP与JAR内部的" + field + "不一致");
    }
}