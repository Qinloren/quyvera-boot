package com.zeeyeh.quyvera.plugin.logging;

import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogEvent;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogLevel;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * 支持启动缓冲及异步批量写入的插件日志接收器。
 * @author Qinloren
 * @date 2026/12/31 18:29
 */
public final class BufferedPluginLogSink implements PluginLogSink, AutoCloseable {

    private static final System.Logger LOGGER = System.getLogger(BufferedPluginLogSink.class.getName());
    private static final int DEFAULT_CAPACITY = 4096;
    private static final int BATCH_SIZE = 200;
    private static final long CLOSE_TIMEOUT = 10000;
    private final ArrayBlockingQueue<PluginLogEvent> queue;
    private final PluginLogLevel minimumLevel;
    private final AtomicLong droppedCount = new AtomicLong();
    private final AtomicLong failedCount = new AtomicLong();
    private final Object lifecycleLock = new Object();

    private volatile boolean closed;
    private volatile Consumer<List<PluginLogEvent>> writer;
    private Thread worker;

    public BufferedPluginLogSink() {
        this(DEFAULT_CAPACITY, PluginLogLevel.INFO);
    }

    public BufferedPluginLogSink(int capacity, PluginLogLevel minimumLevel) {
        this.queue = new ArrayBlockingQueue<>(capacity);
        this.minimumLevel = Objects.requireNonNull(minimumLevel);
    }

    @Override
    public void publish(PluginLogEvent event) {
        Objects.requireNonNull(event);
        if (event.level().ordinal() < minimumLevel.ordinal()) {
            return;
        }
        synchronized (lifecycleLock) {
            if (closed || !queue.offer(event)) {
                droppedCount.incrementAndGet();
            }
        }
    }

    /**
     * 绑定实际数据库写入器并启动消费线程。
     *
     * @param writer 批量写入器
     */
    public void start(Consumer<List<PluginLogEvent>> writer) {
        Objects.requireNonNull(writer);
        synchronized (lifecycleLock) {
            if (closed) {
                throw new IllegalStateException("日志接收器已关闭");
            }
            if (worker != null) {
                throw new IllegalStateException("日志接收器已启动");
            }
            this.writer = writer;
            worker = Thread.ofPlatform().name("quyvera-plugin-log-writer").daemon(true).unstarted(this::consume);
            worker.setContextClassLoader(BufferedPluginLogSink.class.getClassLoader());
            worker.start();
        }
    }

    private void consume() {
        while (!closed || !queue.isEmpty()) {
            try {
                consumeBatch();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void consumeBatch() throws InterruptedException {
        PluginLogEvent first = queue.poll(500, TimeUnit.MILLISECONDS);
        if (first == null) {
            return;
        }
        List<PluginLogEvent> batch = new ArrayList<>(BATCH_SIZE);
        batch.add(first);
        queue.drainTo(batch, BATCH_SIZE - 1);
        writeBatch(batch);
    }

    private void writeBatch(List<PluginLogEvent> batch) {
        try {
            writer.accept(List.copyOf(batch));
        } catch (RuntimeException | LinkageError e) {
            long count = failedCount.addAndGet(batch.size());
            LOGGER.log(System.Logger.Level.WARNING, "插件日志批量写入失败，累计失败条数: " + count + "，异常类型: " + e.getClass().getName());
        }
    }

    public long getDroppedCount() {
        return droppedCount.get();
    }

    public long getFailedCount() {
        return failedCount.get();
    }

    public int getPendingCount() {
        return queue.size();
    }

    @Override
    public void close() {
        Thread currentWorker;
        synchronized (lifecycleLock) {
            closed = true;
            currentWorker = worker;
        }
        if (currentWorker == null) {
            discardPending();
            return;
        }
        if (currentWorker == Thread.currentThread()) {
            return;
        }
        try {
            currentWorker.join(CLOSE_TIMEOUT);
            if (currentWorker.isAlive()) {
                currentWorker.interrupt();
            }
        } catch (InterruptedException e) {
            currentWorker.interrupt();
            Thread.currentThread().interrupt();
        } finally {
            discardPending();
        }
    }

    private void discardPending() {
        List<PluginLogEvent> remaining = new ArrayList<>();
        queue.drainTo(remaining);
        droppedCount.addAndGet(remaining.size());
    }
}