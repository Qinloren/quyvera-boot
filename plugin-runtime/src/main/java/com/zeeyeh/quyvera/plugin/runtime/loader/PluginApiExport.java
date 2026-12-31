package com.zeeyeh.quyvera.plugin.runtime.loader;

import java.util.List;
import java.util.Objects;

/**
 * 插件API导出描述.
 * @param pluginId API提供者插件ID
 * @param classLoader API提供者类加载器
 * @param packages 导出的API包
 * @author Qinloren
 * @date 2026/12/31 22:37
 */
public record PluginApiExport(String pluginId, MemoryPluginClassLoader classLoader, List<String> packages) {

    public PluginApiExport {
        Objects.requireNonNull(pluginId);
        Objects.requireNonNull(classLoader);
        packages = List.copyOf(packages);
    }

    /**
     * 判断指定类是否属于导出的API包.
     *
     * @param className 类全限定名
     * @return 是否属于导出范围
     */
    public boolean matches(String className) {
        return packages.stream().anyMatch(name -> className.startsWith(name + "."));
    }

    /**
     * 加载已导出的API类.
     * @param className 类全限定名
     * @return API类型
     * @throws ClassNotFoundException API类型不存在
     */
    public Class<?> loadClass(String className)
            throws ClassNotFoundException {
        if (!matches(className)) {
            throw new ClassNotFoundException(
                    "插件未导出指定API: " + className);
        }

        return classLoader.loadExportedClass(className);
    }
}