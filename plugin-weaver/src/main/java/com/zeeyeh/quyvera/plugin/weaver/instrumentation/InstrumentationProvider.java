package com.zeeyeh.quyvera.plugin.weaver.instrumentation;

import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;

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
        } catch (ClassNotFoundException e) {
            throw new WeaverException(WeaverErrorCode.AGENT_NOT_INITIALIZED, "请通过-javaagent启动宿主", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Error error && !(error instanceof LinkageError)) {
                throw error;
            }
            throw new WeaverException(WeaverErrorCode.AGENT_INITIALIZATION_FAILED, cause == null ? e : cause);
        } catch (ExceptionInInitializerError e) {
            throw new WeaverException(WeaverErrorCode.AGENT_INITIALIZATION_FAILED, e);
        } catch (ReflectiveOperationException | ClassCastException | SecurityException e) {
            throw new WeaverException(WeaverErrorCode.AGENT_ACCESS_FAILED, e);
        }
    }
}
