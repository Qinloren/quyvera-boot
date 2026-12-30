package com.zeeyeh.quyvera.plugin.weaver.agent;

import java.lang.instrument.Instrumentation;
import java.util.Objects;

/**
 * JVM Agent持有的唯一Instrumentation实例.
 * @author Qinloren
 * @date 2026/12/30 13:17
 */
final class InstrumentationHolder {
    private static volatile Instrumentation instrumentation;

    private InstrumentationHolder() {
    }

    static synchronized void initialize(Instrumentation value) {
        Objects.requireNonNull(value);
        if (instrumentation != null && instrumentation != value) {
            throw new IllegalStateException("Instrumentation已初始化");
        }
        instrumentation = value;
    }

    static Instrumentation getInstrumentation() {
        return Objects.requireNonNull(instrumentation, "请通过-javaagent启动");
    }
}
