package com.zeeyeh.quyvera.plugin.runtime.logging;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * 插件日志数据清理工具。
 * @author Qinloren
 * @date 2026/12/31 16:57
 */
public final class PluginLogSanitizer {

    private static final int MAX_MESSAGE_LENGTH = 8192;
    private static final int MAX_STACK_TRACE_LENGTH = 65536;
    private static final int MAX_CAUSE_DEPTH = 8;
    private static final int MAX_STACK_FRAMES = 128;

    private PluginLogSanitizer() {
    }

    /**
     * 清理日志消息。
     *
     * @param message 原始消息
     * @return 清理后的消息
     */
    public static String sanitizeMessage(String message) {
        if (message == null || message.isBlank()) {
            return "插件未提供日志内容";
        }
        return truncate(message, MAX_MESSAGE_LENGTH).replace('\0', '\uFFFD');
    }

    /**
     * 将异常转换为不包含原始异常消息的堆栈字符串。
     *
     * @param throwable 异常对象
     * @return 异常堆栈
     */
    public static String sanitizeStackTrace(Throwable throwable) {
        if (throwable == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth < MAX_CAUSE_DEPTH && visited.add(current) && builder.length() < MAX_STACK_TRACE_LENGTH) {
            if (depth > 0) {
                builder.append("Caused by: ");
            }
            builder.append(current.getClass().getName()).append('\n');
            appendFrames(builder, current);
            current = current.getCause();
            depth++;
        }
        if (current != null) {
            builder.append("... remaining causes omitted\n");
        }
        return truncate(builder.toString(), MAX_STACK_TRACE_LENGTH).replace('\0', '\uFFFD');
    }

    /**
     * 追加异常堆栈元素。
     */
    private static void appendFrames(StringBuilder builder, Throwable throwable) {
        StackTraceElement[] frames = throwable.getStackTrace();
        int count = Math.min(frames.length, MAX_STACK_FRAMES);
        for (int i = 0; i < count; i++) {
            if (builder.length() >= MAX_STACK_TRACE_LENGTH) {
                return;
            }
            builder.append("\tat ").append(frames[i]).append('\n');
        }
        if (frames.length > count) {
            builder.append("\t... ").append(frames.length - count).append(" more\n");
        }
    }

    /**
     * 截断字符串，避免破坏Unicode代理对。
     * @param value 原始字符串
     * @param maximumLength 最大长度
     * @return 截断后的字符串
     */
    public static String truncate(String value, int maximumLength) {
        if (maximumLength <= 0) {
            throw new IllegalArgumentException("最大长度必须大于0");
        }
        if (value == null || value.length() <= maximumLength) {
            return value;
        }
        int end = maximumLength - 1;
        if (end > 0 && Character.isHighSurrogate(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end) + "…";
    }
}