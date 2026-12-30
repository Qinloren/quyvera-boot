package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.registry.DefaultPatchRegistrar;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.api.QuyveraPlugin;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchProvider;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * 先加载PatchProvider，插件主类仅在正式激活阶段实例化.
 * @author Qinloren
 * @date 2026/12/30 13:12
 */
public final class PluginLoader {
    /** 已读取转换规则的插件加载器. */
    public record Prepared(PluginClassLoader classLoader, List<PatchDefinition> patches) implements AutoCloseable {
        @Override
        public void close() throws java.io.IOException {
            classLoader.close();
        }
    }

    private final ClassLoader hostLoader;
    public PluginLoader(ClassLoader hostLoader) {
        this.hostLoader = hostLoader;
    }

    public Prepared prepare(Path jar, PluginManifest manifest) throws Exception {
        PluginClassLoader loader = new PluginClassLoader(jar, hostLoader);
        try {
            var registrar = new DefaultPatchRegistrar();
            withLoader(loader, () -> {
                for (String name : manifest.patchProviders()) {
                    instantiate(loader, name, PatchProvider.class).register(registrar);
                }
                return null;
            });
            return new Prepared(loader, registrar.freeze());
        } catch (Exception | LinkageError e) {
            try {
                loader.close();
            } catch (Exception close) {
                e.addSuppressed(close);
            }
            throw e;
        }
    }

    public QuyveraPlugin instantiateMain(Prepared prepared, PluginManifest manifest) throws Exception {
        return withLoader(prepared.classLoader(), () -> {
            PluginMeta meta = manifest.pluginMeta();
            Class<?> type = Class.forName(meta.mainClass(), false, prepared.classLoader());
            if (type.getClassLoader() != prepared.classLoader()) {
                throw new IllegalArgumentException("插件主类必须由当前插件定义");
            }
            return type.asSubclass(QuyveraPlugin.class).getConstructor(PluginMeta.class).newInstance(meta);
        });
    }

    private static <T> T instantiate(PluginClassLoader loader, String name,
        Class<T> contract) throws ReflectiveOperationException {
        Class<?> type = Class.forName(name, false, loader);
        if (type.getClassLoader() != loader) {
            throw new IllegalArgumentException("入口类必须由当前插件定义: " + name);
        }
        return type.asSubclass(contract).getConstructor().newInstance();
    }

    public static <T> T withLoader(ClassLoader loader, Callable<T> action) throws Exception {
        Thread thread = Thread.currentThread();
        ClassLoader old = thread.getContextClassLoader();
        thread.setContextClassLoader(loader);
        try {
            return action.call();
        } finally {
            thread.setContextClassLoader(old);
        }
    }
}
