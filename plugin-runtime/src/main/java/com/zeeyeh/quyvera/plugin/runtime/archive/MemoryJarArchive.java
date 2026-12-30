package com.zeeyeh.quyvera.plugin.runtime.archive;

import com.zeeyeh.quyvera.plugin.runtime.constant.MemoryJarConstants;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

/**
 * 内存JAR归档数据。
 * @author Qinloren
 * @date 2026/12/30 17:25
 */
public final class MemoryJarArchive implements AutoCloseable {

    private final Map<String, byte[]> entries;

    private boolean closed;

    /**
     * 接管已解析的归档数据。
     *
     * @param entries 归档条目，调用方不得继续修改其中的字节数组
     */
    MemoryJarArchive(Map<String, byte[]> entries) {
        this.entries = new LinkedHashMap<>(Objects.requireNonNull(entries, "归档条目不能为空"));
    }

    /**
     * 判断归档条目是否存在。
     */
    public synchronized boolean contains(String name) {
        ensureOpen();
        return entries.containsKey(name);
    }

    /**
     * 获取归档条目字节数据。
     */
    public synchronized byte[] getEntry(String name) {
        ensureOpen();
        byte[] data = entries.get(name);
        return data == null ? null : data.clone();
    }

    /**
     * 获取Java类文件字节数据。
     */
    public synchronized byte[] getClassBytes(String className) {
        ensureOpen();
        String entryName = className.replace('.', '/') + MemoryJarConstants.CLASS_SUFFIX;
        return getEntry(entryName);
    }

    /**
     * 判断指定Java类是否存在。
     */
    public synchronized boolean containsClass(String className) {
        ensureOpen();
        String entryName = className.replace('.', '/') + MemoryJarConstants.CLASS_SUFFIX;
        return entries.containsKey(entryName);
    }

    /**
     * 打开内存资源输入流。
     */
    public synchronized InputStream openResource(String name) {
        ensureOpen();
        byte[] data = entries.get(name);
        if (data == null) {
            return null;
        }
        return new ByteArrayInputStream(data.clone());
    }

    /**
     * 获取全部归档条目名称。
     */
    public synchronized Set<String> getEntryNames() {
        ensureOpen();
        return Set.copyOf(entries.keySet());
    }

    public synchronized int getEntryCount() {
        ensureOpen();
        return entries.size();
    }

    public synchronized long getTotalSize() {
        ensureOpen();
        return entries.values()
                .stream()
                .mapToLong(data -> data.length)
                .sum();
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    /**
     * 清理归档持有的明文数据。
     */
    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        entries.values().forEach(data -> Arrays.fill(data, (byte) 0));
        entries.clear();
        closed = true;
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("内存JAR归档已经释放");
        }
    }
}