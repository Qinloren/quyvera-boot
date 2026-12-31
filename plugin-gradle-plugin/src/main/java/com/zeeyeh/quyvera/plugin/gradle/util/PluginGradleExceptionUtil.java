package com.zeeyeh.quyvera.plugin.gradle.util;

import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import org.gradle.api.GradleException;

/**
 * Gradle插件异常转换工具。
 * @author Qinloren
 * @date 2026/12/31 15:21
 */
public final class PluginGradleExceptionUtil {

    private PluginGradleExceptionUtil() {
    }

    /**
     * 将QYP异常转换为Gradle构建异常。
     *
     * @param operation 操作名称
     * @param exception QYP异常
     * @return Gradle异常
     */
    public static GradleException convert(String operation, QypPackageException exception) {
        String message = operation + " [" + exception.getCode().name() + "]: " + exception.getCode().getMessage();
        return new GradleException(message, exception);
    }
}