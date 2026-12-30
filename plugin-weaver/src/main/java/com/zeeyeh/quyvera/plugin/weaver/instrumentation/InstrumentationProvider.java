package com.zeeyeh.quyvera.plugin.weaver.instrumentation;

import java.lang.instrument.Instrumentation;
import java.lang.reflect.InvocationTargetException;

/**
 * 从系统类加载器获取Agent实例，兼容Spring Boot嵌套JAR.
 * @author Qinloren
 * @date 2026/12/30 13:18
 */
public final class InstrumentationProvider {
    private static final String AGENT_CLASS = "com.zeeyeh.quyvera.plugin.weaver.agent.WeaverAgent";

    private InstrumentationProvider() {
    }

    public static Instrumentation getInstrumentation() {
        try {
            Class<?> agent = Class.forName(AGENT_CLASS, true, ClassLoader.getSystemClassLoader());
            return (Instrumentation) agent.getMethod("getInstrumentation").invoke(null);
        } catch (InvocationTargetException exception) {
            throw new IllegalStateException("Agent初始化失败", exception.getCause());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("请通过-javaagent启动", exception);
        }
    }
}
