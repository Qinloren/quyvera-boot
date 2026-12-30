package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;

import java.util.Objects;

/**
 * 已完成验证和内存解密的插件包。
 *
 * @param manifest QYP分发描述信息
 * @param classLoader 插件内存类加载器
 * @author Qinloren
 * @date 2026/12/30 18:48
 */
public record PreparedPluginPackage(QypManifest manifest, MemoryPluginClassLoader classLoader) implements AutoCloseable {

    public PreparedPluginPackage {
        Objects.requireNonNull(manifest);
        Objects.requireNonNull(classLoader);
    }

    @Override
    public void close() {
        classLoader.close();
    }
}