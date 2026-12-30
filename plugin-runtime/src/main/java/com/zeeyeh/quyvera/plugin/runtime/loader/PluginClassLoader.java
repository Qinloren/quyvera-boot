package com.zeeyeh.quyvera.plugin.runtime.loader;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

/**
 * 插件私有类优先；宿主、SDK与平台类统一由父加载器提供。不是安全沙箱.
 * @author Qinloren
 * @date 2026/12/30 13:12
 */
public final class PluginClassLoader extends URLClassLoader {
    static {
        registerAsParallelCapable();
    }

    public PluginClassLoader(Path jar, ClassLoader hostLoader) throws MalformedURLException {
        super(new URL[] {
            jar.toUri().toURL()
        }, hostLoader);
    }

    private static boolean shared(String name) {
        return name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jakarta.")
        || name.startsWith("jdk.") || name.startsWith("sun.") || name.startsWith("com.zeeyeh.quyvera.");
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> type = findLoadedClass(name);
            if (type == null) {
                if (shared(name)) {
                    type = getParent().loadClass(name);
                } else {
                    try {
                        type = findClass(name);
                    } catch (ClassNotFoundException e) {
                        type = getParent().loadClass(name);
                    }
                }
            }
            if (resolve) {
                resolveClass(type);
            }
            return type;
        }
    }
}
