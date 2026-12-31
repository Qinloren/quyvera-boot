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
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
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
        } catch (ZipException e) {
            throw new QypPackageException(QypErrorCode.ARCHIVE_FORMAT_INVALID, e);
        } catch (IOException e) {
            throw new QypPackageException(QypErrorCode.PACKAGE_READ_FAILED, e);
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
            throw new QypPackageException(QypErrorCode.ARCHIVE_ENTRY_COUNT_EXCEEDED);
        }
        if (entry.isDirectory()) {
            throw new QypPackageException(QypErrorCode.ENTRY_DIRECTORY_UNSUPPORTED);
        }
        String name = entry.getName();
        QypEntryValidator.validateName(name);
        QypEntryValidator.validateSize(name, entry.getSize());
        if (entries.containsKey(name)) {
            throw new QypPackageException(QypErrorCode.DUPLICATE_ENTRY, "存在重复归档条目: " + name);
        }
    }

    private byte[] readEntry(ZipFile zipFile, ZipEntry entry, long remainingSize) throws IOException {
        String name = entry.getName();
        long maximumSize = Math.min(QypEntryValidator.getMaximumSize(name), remainingSize);
        if (entry.getSize() > maximumSize) {
            throw new QypPackageException(QypErrorCode.ARCHIVE_EXPANDED_SIZE_EXCEEDED);
        }
        byte[] data;
        try (InputStream input = zipFile.getInputStream(entry)) {
            data = input.readNBytes(Math.toIntExact(maximumSize + 1));
        }
        if (data.length > maximumSize) {
            QypErrorCode code = data.length > QypEntryValidator.getMaximumSize(name) ? QypErrorCode.ENTRY_SIZE_EXCEEDED : QypErrorCode.ARCHIVE_EXPANDED_SIZE_EXCEEDED;
            throw new QypPackageException(code);
        }
        QypEntryValidator.validateSize(name, data.length);
        verifyEntry(entry, data);
        return data;
    }

    private void verifyEntry(ZipEntry entry, byte[] data) {
        if (entry.getSize() != data.length) {
            throw new QypPackageException(QypErrorCode.ENTRY_LENGTH_MISMATCH, "归档条目实际长度不一致: " + entry.getName());
        }
        CRC32 crc = new CRC32();
        crc.update(data);
        if (entry.getCrc() != crc.getValue()) {
            throw new QypPackageException(QypErrorCode.ENTRY_CRC_MISMATCH, "归档条目CRC校验失败: " + entry.getName());
        }
    }

    private void validateFile(Path file) throws IOException {
        Objects.requireNonNull(file, "插件分发包路径不能为空");
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new QypPackageException(QypErrorCode.PACKAGE_NOT_FOUND);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new QypPackageException(QypErrorCode.PACKAGE_FILE_INVALID);
        }
        long size = Files.size(file);
        if (size == 0) {
            throw new QypPackageException(QypErrorCode.PACKAGE_EMPTY);
        }
        if (size > QypConstants.MAX_PACKAGE_SIZE) {
            throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE);
        }
    }
}