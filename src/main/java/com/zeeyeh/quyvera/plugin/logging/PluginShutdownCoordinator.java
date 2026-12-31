package com.zeeyeh.quyvera.plugin.logging;

import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 插件运行时与日志接收器关闭协调器。
 * @author Qinloren
 * @date 2026/12/31 18:36
 */
public final class PluginShutdownCoordinator implements AutoCloseable {

    private final PluginRuntime runtime;
    private final BufferedPluginLogSink logSink;
    private final AtomicBoolean closed = new AtomicBoolean();

    public PluginShutdownCoordinator(PluginRuntime runtime, BufferedPluginLogSink logSink) {
        this.runtime = runtime;
        this.logSink = logSink;
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }

        try {
            runtime.shutdown();
        } finally {
            logSink.close();
        }
    }
}