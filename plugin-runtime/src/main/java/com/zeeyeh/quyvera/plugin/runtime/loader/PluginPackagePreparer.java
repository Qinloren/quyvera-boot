package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.model.QypPackageContent;
import com.zeeyeh.quyvera.plugin.runtime.archive.MemoryJarArchive;
import com.zeeyeh.quyvera.plugin.runtime.archive.MemoryJarReader;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;

/**
 * QYP插件包内存加载预处理器。
 * @author Qinloren
 * @date 2026/12/30 18:48
 */
public final class PluginPackagePreparer {

    private final QypPackageManager packageManager;
    private final ClassLoader hostClassLoader;
    private final MemoryJarReader jarReader;

    public PluginPackagePreparer(QypPackageManager packageManager, ClassLoader hostClassLoader) {
        this.packageManager = Objects.requireNonNull(packageManager);
        this.hostClassLoader = Objects.requireNonNull(hostClassLoader);
        this.jarReader = new MemoryJarReader();
    }

    /**
     * 验证、解密并准备插件内存类加载器。
     * @param packagePath 加密QYP分发包路径
     * @return 已准备的插件包
     * @throws IOException 归档读取失败
     */
    public PreparedPluginPackage prepare(Path packagePath) throws IOException {
        URL location = packagePath.toUri().toURL();
        try (QypPackageContent content = packageManager.read(packagePath)) {
            MemoryJarArchive archive = readArchive(content);
            boolean success = false;
            try {
                MemoryPluginClassLoader classLoader = new MemoryPluginClassLoader(archive, hostClassLoader, location);
                PreparedPluginPackage prepared = new PreparedPluginPackage(content.getManifest(), classLoader);
                success = true;
                return prepared;
            } finally {
                if (!success) {
                    archive.close();
                }
            }
        }
    }

    private MemoryJarArchive readArchive(QypPackageContent content) throws IOException {
        byte[] jarBytes = content.getJarBytes();
        try {
            return jarReader.read(jarBytes);
        } finally {
            Arrays.fill(jarBytes, (byte) 0);
        }
    }
}