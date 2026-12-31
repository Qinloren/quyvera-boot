package com.zeeyeh.quyvera.plugin.runtime.storage;

import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * 插件存储目录独占锁。
 * @author Qinloren
 * @date 2026/12/31 20:19
 */
public final class PluginStorageLock implements AutoCloseable {

    private final FileChannel channel;
    private final FileLock lock;

    private PluginStorageLock(FileChannel channel, FileLock lock) {
        this.channel = channel;
        this.lock = lock;
    }

    /**
     * 获取插件存储目录独占锁。
     *
     * @param rootDirectory 插件存储根目录
     * @return 存储目录锁
     * @throws IOException 获取锁失败
     */
    public static PluginStorageLock acquire(Path rootDirectory)
            throws IOException {
        Path root = StorageFileUtil.initializeDirectory(rootDirectory);
        Path lockFile = root.resolve(".runtime.lock");

        FileChannel channel = FileChannel.open(
                lockFile,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                LinkOption.NOFOLLOW_LINKS);

        try {
            FileLock lock = channel.tryLock();

            if (lock == null) {
                throw new IOException("插件存储目录已被其他进程占用");
            }

            return new PluginStorageLock(channel, lock);
        } catch (OverlappingFileLockException e) {
            IOException failure =
                    new IOException("插件存储目录已被当前进程占用", e);
            closeOnFailure(channel, failure);
            throw failure;
        } catch (IOException | RuntimeException | Error e) {
            closeOnFailure(channel, e);
            throw e;
        }
    }

    private static void closeOnFailure(
            FileChannel channel, Throwable failure) {
        try {
            channel.close();
        } catch (IOException e) {
            failure.addSuppressed(e);
        }
    }

    /**
     * 释放存储目录锁。
     *
     * @throws IOException 释放失败
     */
    @Override
    public synchronized void close() throws IOException {
        try {
            if (lock.isValid()) {
                lock.release();
            }
        } finally {
            channel.close();
        }
    }
}