package com.zeeyeh.quyvera.plugin.pkg.archive;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypErrorCode;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypArchive;
import com.zeeyeh.quyvera.plugin.pkg.validation.QypEntryValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * QYP归档写入器。
 * @author Qinloren
 * @date 2026/12/30 16:00
 */
public final class QypArchiveWriter {

    private static final System.Logger LOGGER = System.getLogger(QypArchiveWriter.class.getName());

    /**
     * 将归档数据写入QYP文件。
     */
    public void write(Path outputFile, QypArchive archive) {
        Path target = outputFile.toAbsolutePath().normalize();
        validateOutputFile(target);
        validateArchive(archive);
        Path temporaryFile = null;
        try {
            Files.createDirectories(target.getParent());
            temporaryFile = Files.createTempFile(target.getParent(), ".qyp-build-", ".tmp");
            writeEntries(temporaryFile, archive);
            if (Files.size(temporaryFile) > QypConstants.MAX_PACKAGE_SIZE) {
                throw new QypPackageException(QypErrorCode.PACKAGE_TOO_LARGE);
            }
            try {
                Files.move(temporaryFile, target);
            } catch (FileAlreadyExistsException e) {
                throw new QypPackageException(QypErrorCode.PACKAGE_OUTPUT_ALREADY_EXISTS, e);
            }
        } catch (IOException e) {
            throw new QypPackageException(QypErrorCode.PACKAGE_WRITE_FAILED, e);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private void writeEntries(Path file, QypArchive archive) throws IOException {
        try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(file), StandardCharsets.UTF_8)) {
            List<String> names = archive.getEntryNames()
                    .stream()
                    .sorted()
                    .toList();
            for (String name : names) {
                writeEntry(output, name, archive.getEntry(name));
            }
        }
    }

    private void writeEntry(ZipOutputStream output, String name, byte[] data) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        CRC32 crc = new CRC32();
        crc.update(data);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(data.length);
        entry.setCompressedSize(data.length);
        entry.setCrc(crc.getValue());
        output.putNextEntry(entry);
        output.write(data);
        output.closeEntry();
    }

    private void validateArchive(QypArchive archive) {
        long totalSize = 0;
        for (String name : archive.getEntryNames()) {
            byte[] data = archive.getEntry(name);
            QypEntryValidator.validateSize(name, data.length);
            totalSize += data.length;
            if (totalSize > QypConstants.MAX_EXPANDED_SIZE) {
                throw new QypPackageException(QypErrorCode.ARCHIVE_EXPANDED_SIZE_EXCEEDED);
            }
        }
    }

    private void validateOutputFile(Path file) {
        String name = file.getFileName().toString();
        if (!name.endsWith(QypConstants.FILE_EXTENSION)) {
            throw new QypPackageException(QypErrorCode.PACKAGE_EXTENSION_INVALID);
        }
        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new QypPackageException(QypErrorCode.PACKAGE_OUTPUT_ALREADY_EXISTS, "目标插件分发包已经存在: " + file);
        }
    }

    private void deleteTemporaryFile(Path file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException | SecurityException e) {
            LOGGER.log(System.Logger.Level.WARNING, "清理临时插件分发包失败", e);
        }
    }
}
