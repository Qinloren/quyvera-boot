package com.zeeyeh.quyvera.plugin.pkg.validation;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;

import java.util.Set;

/**
 * QYP归档条目校验器。
 * @author Qinloren
 * @date 2026/12/30 15:53
 */
public final class QypEntryValidator {

    private static final Set<String> REQUIRED_ENTRIES = Set.of(
            QypConstants.MANIFEST_FILE,
            QypConstants.PAYLOAD_FILE,
            QypConstants.SIGNATURE_FILE
    );

    private static final Set<String> RESOURCE_ENTRIES = Set.of(
            "icon.png",
            "README.md",
            "CHANGELOG.md",
            "LICENSE"
    );

    private QypEntryValidator() {
    }

    /**
     * 校验归档条目名称。
     */
    public static void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > QypConstants.MAX_ENTRY_NAME_LENGTH) {
            throw new QypPackageException(QypErrorCode.ENTRY_NAME_INVALID);
        }
        if (!REQUIRED_ENTRIES.contains(name) && !RESOURCE_ENTRIES.contains(name)) {
            throw new QypPackageException(QypErrorCode.ENTRY_UNSUPPORTED, "不支持的归档条目: " + name);
        }
    }

    /**
     * 判断是否为附加资源。
     */
    public static boolean isResource(String name) {
        return RESOURCE_ENTRIES.contains(name);
    }

    /**
     * 获取指定条目允许的最大字节数。
     */
    public static long getMaximumSize(String name) {
        validateName(name);
        return switch (name) {
            case QypConstants.MANIFEST_FILE -> QypConstants.MAX_MANIFEST_SIZE;
            case QypConstants.PAYLOAD_FILE -> QypConstants.MAX_PAYLOAD_SIZE;
            case QypConstants.SIGNATURE_FILE -> QypConstants.MAX_SIGNATURE_SIZE;
            default -> QypConstants.MAX_RESOURCE_SIZE;
        };
    }

    /**
     * 校验必要条目是否完整。
     */
    public static void validateRequiredEntries(Set<String> entries) {
        for (String required : REQUIRED_ENTRIES) {
            if (!entries.contains(required)) {
                throw new QypPackageException(
                        QypErrorCode.MISSING_ENTRY, "缺少必要归档条目：" + required
                );
            }
        }
    }

    /**
     * 校验实际条目大小。
     */
    public static void validateSize(String name, long size) {
        long maximumSize = getMaximumSize(name);
        if (size < 0) {
            throw new QypPackageException(QypErrorCode.ENTRY_SIZE_INVALID, "归档条目大小不合法: " + name);
        }
        if (size > maximumSize) {
            throw new QypPackageException(QypErrorCode.ENTRY_SIZE_EXCEEDED, "归档条目大小超过限制: " + name);
        }
        if (size == 0 && REQUIRED_ENTRIES.contains(name)) {
            throw new QypPackageException(QypErrorCode.ENTRY_EMPTY, "必要归档条目不能为空: " + name);
        }
    }
}