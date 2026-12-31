package com.zeeyeh.quyvera.plugin.runtime.lifecycle;

import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;

import java.time.Duration;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 控制回调进入、停止新回调、等待在途回调退出.
 * @author Qinloren
 * @date 2026/12/30 13:11
 */
public final class CallbackGate {
    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition idle = lock.newCondition();
    private final ClassLoader loader;
    private boolean accepting;
    private int active;
    public CallbackGate(ClassLoader loader) {
        this.loader = loader;
    }

    public static boolean inCallback() {
        return currentDepth() > 0;
    }

    public void open() {
        lock.lock();
        try {
            accepting = true;
        } finally {
            lock.unlock();
        }
    }

    public boolean isOpen() {
        lock.lock();
        try {
            return accepting;
        } finally {
            lock.unlock();
        }
    }

    private static int currentDepth() {
        Integer depth = DEPTH.get();
        if (depth == null) {
            DEPTH.remove();
            return 0;
        }
        return depth;
    }

    public Lease enter() {
        lock.lock();
        try {
            if (!accepting) {
                return null;
            }
            Thread thread = Thread.currentThread();
            ClassLoader previous = thread.getContextClassLoader();
            thread.setContextClassLoader(loader);
            active++;
            DEPTH.set(currentDepth() + 1);
            return new Lease(thread, previous);
        } finally {
            lock.unlock();
        }
    }

    public void pauseAndDrain(Duration timeout) throws InterruptedException {
        if (inCallback()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.REENTRANT_MANAGEMENT);
        }
        lock.lockInterruptibly();
        try {
            accepting = false;
            long nanos = timeout.toNanos();
            while (active > 0) {
                if (nanos <= 0) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CALLBACK_TIMEOUT);
                }
                nanos = idle.awaitNanos(nanos);
            }
        } finally {
            lock.unlock();
        }
    }

    /** 单次回调的进入凭证，必须在进入线程关闭. */
    public final class Lease implements AutoCloseable {
        private final Thread thread;
        private final ClassLoader previous;
        private boolean closed;
        private Lease(Thread thread, ClassLoader previous) {
            this.thread = thread;
            this.previous = previous;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            if (Thread.currentThread() != thread) {
                throw new IllegalStateException("Lease只能由进入线程关闭");
            }
            closed = true;
            try {
                thread.setContextClassLoader(previous);
            } finally {
                int depth = currentDepth() - 1;
                if (depth == 0) {
                    DEPTH.remove();
                } else {
                    DEPTH.set(depth);
                }
                lock.lock();
                try {
                    if (--active == 0) {
                        idle.signalAll();
                    }
                } finally {
                    lock.unlock();
                }
            }
        }
    }
}
