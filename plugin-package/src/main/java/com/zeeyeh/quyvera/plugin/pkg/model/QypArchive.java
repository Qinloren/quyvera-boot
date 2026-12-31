package com.zeeyeh.quyvera.plugin.pkg.model;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypEntryValidator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * QYP原始归档数据。
 * @author Qinloren
 * @date 2026/12/30 15:54
 */
public final class QypArchive {

    private final Map<String, byte[]> entries;

    public QypArchive(Map<String, byte[]> entries) {
        Objects.requireNonNull(entries, "归档条目不能为空");
        QypEntryValidator.validateRequiredEntries(entries.keySet());
        if (entries.size() > QypConstants.MAX_ENTRY_COUNT) {
            throw new QypPackageException(QypErrorCode.ARCHIVE_ENTRY_COUNT_EXCEEDED);
        }
        long totalSize = 0;
        for (var entry : entries.entrySet()) {
            String name = entry.getKey();
            byte[] data = entry.getValue();
            Objects.requireNonNull(data, "归档条目数据不能为空");
            QypEntryValidator.validateName(name);
            QypEntryValidator.validateSize(name, data.length);
            totalSize += data.length;
            if (totalSize > QypConstants.MAX_EXPANDED_SIZE) {
                throw new QypPackageException(QypErrorCode.ARCHIVE_EXPANDED_SIZE_EXCEEDED);
            }
        }
        Map<String, byte[]> copy = new LinkedHashMap<>();
        entries.forEach((name, data) -> copy.put(name, data.clone()));
        this.entries = Map.copyOf(copy);
    }

    /**
     * 获取指定归档条目。
     */
    public byte[] getEntry(String name) {
        return requireEntry(name).clone();
    }

    public boolean contains(String name) {
        return entries.containsKey(name);
    }

    public Set<String> getEntryNames() {
        return entries.keySet();
    }

    /**
     * 获取所有附加资源。
     */
    public Map<String, byte[]> getResources() {
        Map<String, byte[]> resources = new LinkedHashMap<>();
        entries.forEach((name, data) -> {
            if (QypEntryValidator.isResource(name)) {
                resources.put(name, data.clone());
            }
        });
        return Map.copyOf(resources);
    }

    /**
     * 获取归档条目大小，不复制条目数据。
     *
     * @param name 条目名称
     * @return 条目字节大小
     */
    public int getEntrySize(String name) {
        return requireEntry(name).length;
    }

    /**
     * 验证归档条目的SHA-256摘要。
     * @param name 条目名称
     * @param expectedSha256 期望摘要
     * @return 摘要是否匹配
     */
    public boolean verifyEntrySha256(String name, String expectedSha256) {
        return DigestUtil.verifySha256(requireEntry(name), expectedSha256);
    }

    private byte[] requireEntry(String name) {
        byte[] data = entries.get(name);
        if (data == null) {
            throw new QypPackageException(QypErrorCode.MISSING_ENTRY, "归档条目不存在：" + name);
        }
        return data;
    }
}