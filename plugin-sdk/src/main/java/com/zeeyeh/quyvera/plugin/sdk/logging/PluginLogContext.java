package com.zeeyeh.quyvera.plugin.sdk.logging;

/**
 * 插件日志链路上下文。
 * @author Qinloren
 * @date 2026/12/31 17:06
 */
public final class PluginLogContext {

    private static final ThreadLocal<Context> CURRENT = new ThreadLocal<>();

    private PluginLogContext() {
    }

    /**
     * 插件日志链路上下文.
     *
     * @param traceId 链路Id
     * @param operatorId 操作者Id
     */
    public record Context(String traceId, Long operatorId) {

        public Context {
            if (traceId != null && (traceId.isBlank() || traceId.length() > 64)) {
                throw new IllegalArgumentException("日志链路Id不合法");
            }
            if (operatorId != null && operatorId <= 0) {
                throw new IllegalArgumentException("日志操作者Id不合法");
            }
        }
    }

    /**
     * 获取当前日志上下文。
     *
     * @return 当前上下文
     */
    public static Context current() {
        return CURRENT.get();
    }

    public static String getTraceId() {
        Context context = CURRENT.get();
        return context == null ? null : context.traceId();
    }

    public static Long getOperatorId() {
        Context context = CURRENT.get();
        return context == null ? null : context.operatorId();
    }

    /**
     * 创建日志上下文作用域。
     *
     * @param traceId 链路Id
     * @param operatorId 操作者Id
     * @return 上下文作用域
     */
    public static Scope open(String traceId, Long operatorId) {
        Context previous = CURRENT.get();
        Context context = new Context(traceId, operatorId);
        CURRENT.set(context);
        return new Scope(previous, context);
    }

    public static final class Scope implements AutoCloseable {

        private final Thread owner = Thread.currentThread();
        private final Context previous;
        private final Context context;
        private boolean closed;

        private Scope(Context previous, Context context) {
            this.previous = previous;
            this.context = context;
        }

        @Override
        public void close() {
            if (Thread.currentThread() != owner) {
                throw new IllegalStateException("日志上下文不能跨线程关闭");
            }
            if (closed) {
                return;
            }
            if (CURRENT.get() != context) {
                throw new IllegalStateException("日志上下文关闭顺序不正确");
            }
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
            closed = true;
        }
    }
}