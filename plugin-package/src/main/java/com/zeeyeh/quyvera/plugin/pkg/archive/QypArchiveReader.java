package com.zeeyeh.quyvera.plugin.pkg.archive;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypArchive;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypEntryValidator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * QYP安全归档读取器。
 * @author Qinloren
 * @date 2026/12/30 15:59
 */
public final class QypArchiveReader {

    /**
     * 从磁盘读取加密插件分发包。
     */
    public QypArchive read(Path file) {
        try {
            validateFile(file);
            try (ZipFile zipFile = new ZipFile(file.toFile(), StandardCharsets.UTF_8)) {
                return readEntries(zipFile);
            }
        } catch (IOException e) {
            throw new QypPackageException(QypErrorCode.IO_ERROR, "读取插件分发包失败", e);
        }
    }

    private QypArchive readEntries(ZipFile zipFile) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
        long totalSize = 0;
        int entryCount = 0;
        while (enumeration.hasMoreElements()) {
            ZipEntry entry = enumeration.nextElement();
            entryCount++;
            validateEntry(entry, entries, entryCount);
            long remainingSize = QypConstants.MAX_EXPANDED_SIZE - totalSize;
            byte[] data = readEntry(zipFile, entry, remainingSize);
            totalSize += data.length;
            entries.put(entry.getName(), data);
        }
        QypEntryValidator.validateRequiredEntries(entries.keySet());
        return new QypArchive(entries);
    }

    private void validateEntry(ZipEntry entry, Map<String, byte[]> entries, int entryCount) {
        if (entryCount > QypConstants.MAX_ENTRY_COUNT) {
            throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE, "归档条目数量超过限制");
        }
        if (entry.isDirectory()) {
            throw new QypPackageException(QypErrorCode.INVALID_ENTRY, "QYP不允许包含目录条目");
        }
        String name = entry.getName();
        QypEntryValidator.validateName(name);
        QypEntryValidator.validateSize(name, entry.getSize());
        if (entries.containsKey(name)) {
            throw new QypPackageException(QypErrorCode.DUPLICATE_ENTRY, "存在重复归档条目：" + name);
        }
    }

    private byte[] readEntry(ZipFile zipFile, ZipEntry entry, long remainingSize) throws IOException {
        String name = entry.getName();
        long maximumSize = Math.min(QypEntryValidator.getMaximumSize(name), remainingSize
        );
        if (entry.getSize() > maximumSize) {
            throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE, "归档解压数据超过限制");
        }
        byte[] data;
        try (InputStream input = zipFile.getInputStream(entry)) {
            data = input.readNBytes(Math.toIntExact(maximumSize + 1));
        }
        if (data.length > maximumSize) {
            throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE, "归档实际解压大小超过限制");
        }
        QypEntryValidator.validateSize(name, data.length);
        verifyEntry(entry, data);
        return data;
    }

    private void verifyEntry(ZipEntry entry, byte[] data) {
        CRC32 crc = new CRC32();
        crc.update(data);
        if (entry.getSize() != data.length || entry.getCrc() != crc.getValue()) {
            throw new QypPackageException(QypErrorCode.INVALID_ENTRY, "归档条目损坏：" + entry.getName());
        }
    }

    private void validateFile(Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file)) {
            throw new QypPackageException(QypErrorCode.INVALID_PACKAGE, "插件分发包不存在或不是普通文件");
        }
        long size = Files.size(file);
        if (size == 0) {
            throw new QypPackageException(QypErrorCode.INVALID_PACKAGE, "插件分发包不能为空");
        }
        if (size > QypConstants.MAX_PACKAGE_SIZE) {
            throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE, "插件分发包大小超过限制");
        }
    }
}