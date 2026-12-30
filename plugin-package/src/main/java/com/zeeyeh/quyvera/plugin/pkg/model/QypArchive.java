package com.zeeyeh.quyvera.plugin.pkg.model;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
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
        Map<String, byte[]> copy = new LinkedHashMap<>();
        entries.forEach((name, data) -> {
            Objects.requireNonNull(data, "归档条目数据不能为空");
            QypEntryValidator.validateName(name);
            QypEntryValidator.validateSize(name, data.length);
            copy.put(name, data.clone());
        });
        this.entries = Map.copyOf(copy);
    }

    /**
     * 获取指定归档条目。
     */
    public byte[] getEntry(String name) {
        byte[] data = entries.get(name);
        if (data == null) {
            throw new QypPackageException(QypErrorCode.MISSING_ENTRY, "归档条目不存在：" + name);
        }
        return data.clone();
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
}