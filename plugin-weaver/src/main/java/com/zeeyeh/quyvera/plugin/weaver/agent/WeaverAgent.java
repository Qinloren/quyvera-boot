package com.zeeyeh.quyvera.plugin.weaver.agent;

import java.lang.instrument.Instrumentation;

/**
 * JVM启动阶段的Agent入口.
 * @author Qinloren
 * @date 2026/12/30 13:17
 */
public final class WeaverAgent {
    private WeaverAgent() {
    }

    public static void premain(String args, Instrumentation instrumentation) {
        if (!instrumentation.isRetransformClassesSupported()) {
            throw new IllegalStateException("当前JVM不支持类重新转换");
        }
        InstrumentationHolder.initialize(instrumentation);
        System.getLogger(WeaverAgent.class.getName()).log(System.Logger.Level.INFO, "Quyvera Weaver Agent 初始化成功");
    }

    public static Instrumentation getInstrumentation() {
        return InstrumentationHolder.getInstrumentation();
    }
}
