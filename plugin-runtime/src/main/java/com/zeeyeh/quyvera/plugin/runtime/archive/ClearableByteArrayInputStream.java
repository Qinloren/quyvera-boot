package com.zeeyeh.quyvera.plugin.runtime.archive;

import java.io.ByteArrayInputStream;
import java.util.Arrays;

/**
 * 支持主动清理内部数据的内存输入流。
 * @author Qinloren
 * @date 2026/12/31 20:27
 */
final class ClearableByteArrayInputStream extends ByteArrayInputStream {

    ClearableByteArrayInputStream(byte[] data) {
        super(data);
    }

    @Override
    public synchronized void close() {
        Arrays.fill(buf, (byte) 0);
        buf = new byte[0];
        pos = 0;
        count = 0;
        mark = 0;
    }
}