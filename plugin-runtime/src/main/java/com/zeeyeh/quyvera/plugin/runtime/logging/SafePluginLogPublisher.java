package com.zeeyeh.quyvera.plugin.runtime.logging;

import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogEvent;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * 安全的插件日志发布器。
 * @author Qinloren
 * @date 2026/12/31 16:58
 */
public final class SafePluginLogPublisher {

    private static final System.Logger LOGGER = System.getLogger(SafePluginLogPublisher.class.getName());
    private final PluginLogSink sink;
    private final AtomicLong failedCount = new AtomicLong();
    private final ThreadLocal<Boolean> publishing = new ThreadLocal<>();

    /**
     * 创建安全日志发布器。
     *
     * @param sink 日志接收器
     */
    public SafePluginLogPublisher(PluginLogSink sink) {
        this.sink = Objects.requireNonNull(sink);
    }

    /**
     * 安全发布日志事件。
     *
     * @param supplier 日志事件构建函数
     */
    public void publish(Supplier<PluginLogEvent> supplier) {
        if (Boolean.TRUE.equals(publishing.get())) {
            failedCount.incrementAndGet();
            return;
        }
        publishing.set(Boolean.TRUE);
        try {
            PluginLogEvent event = Objects.requireNonNull(supplier.get());
            sink.publish(event);
        } catch (RuntimeException | LinkageError e) {
            reportFailure(e);
        } finally {
            publishing.remove();
        }
    }

    /**
     * 获取日志发布失败次数。
     *
     * @return 失败次数
     */
    public long getFailedCount() {
        return failedCount.get();
    }

    /**
     * 记录日志发布失败。
     */
    private void reportFailure(Throwable failure) {
        long count = failedCount.incrementAndGet();
        // 在第1、2、4、8、16...次失败时输出警告。
        if ((count & (count - 1)) != 0) {
            return;
        }
        try {
            LOGGER.log(System.Logger.Level.WARNING, "插件日志发布失败，累计次数: " + count + "，异常类型: " + failure.getClass().getName());
        } catch (RuntimeException | LinkageError ignored) {
            // 日志系统自身故障不能影响插件业务。
        }
    }
}