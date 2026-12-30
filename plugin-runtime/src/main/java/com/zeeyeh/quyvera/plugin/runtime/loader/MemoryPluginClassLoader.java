package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.runtime.archive.MemoryJarArchive;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.CodeSource;
import java.security.SecureClassLoader;
import java.security.cert.Certificate;
import java.util.*;

/**
 * 插件内存类加载器。
 * @author Qinloren
 * @date 2026/12/30 17:29
 */
public final class MemoryPluginClassLoader extends SecureClassLoader implements AutoCloseable {

    private static final List<String> PARENT_ONLY_PREFIXES = List.of(
            "java.",
            "javax.",
            "jdk.",
            "sun.",
            "com.sun.",
            "com.zeeyeh.quyvera.",
            "org.objectweb.asm."
    );

    private final UUID archiveId = UUID.randomUUID();
    private final MemoryJarArchive archive;
    private final CodeSource codeSource;
    private boolean closed;

    /**
     * 创建插件内存类加载器。
     * @param archive 内存JAR归档
     * @param parent 宿主类加载器
     * @param packageLocation 加密QYP文件来源URL
     */
    public MemoryPluginClassLoader(MemoryJarArchive archive, ClassLoader parent, URL packageLocation) {
        super(Objects.requireNonNull(parent, "宿主类加载器不能为空"));
        this.archive = Objects.requireNonNull(archive);
        this.codeSource = new CodeSource(Objects.requireNonNull(packageLocation), (Certificate[]) null);
    }

    @Override
    protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        ensureOpen(name);
        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass == null) {
            loadedClass = loadUnresolvedClass(name);
        }
        if (resolve) {
            resolveClass(loadedClass);
        }
        return loadedClass;
    }

    /**
     * 根据类加载策略加载尚未定义的类。
     */
    private Class<?> loadUnresolvedClass(String name) throws ClassNotFoundException {
        if (isParentOnly(name)) {
            return getParent().loadClass(name);
        }
        if (archive.containsClass(name)) {
            return findClass(name);
        }
        return getParent().loadClass(name);
    }

    @Override
    protected synchronized Class<?> findClass(String name) throws ClassNotFoundException {
        ensureOpen(name);
        if (isParentOnly(name)) {
            throw new ClassNotFoundException("禁止插件定义宿主保留类：" + name);
        }
        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass != null) {
            return loadedClass;
        }
        byte[] classBytes = archive.getClassBytes(name);
        if (classBytes == null) {
            throw new ClassNotFoundException(name);
        }
        try {
            defineClassPackage(name);
            return defineClass(name, classBytes, 0, classBytes.length, codeSource);
        } finally {
            Arrays.fill(classBytes, (byte) 0);
        }
    }

    /**
     * 定义插件类所属的Java包。
     */
    private void defineClassPackage(String className) {
        int separator = className.lastIndexOf('.');
        if (separator < 0) {
            return;
        }
        String packageName = className.substring(0, separator);
        if (getDefinedPackage(packageName) == null) {
            definePackage(packageName, null, null, null, null, null, null, null);
        }
    }

    /**
     * 判断类是否只能由宿主加载器加载。
     */
    private boolean isParentOnly(String name) {
        return PARENT_ONLY_PREFIXES.stream().anyMatch(name::startsWith);
    }

    @Override
    protected synchronized URL findResource(String name) {
        if (closed || !archive.contains(name)) {
            return null;
        }
        return MemoryResourceUrlHandler.create(archiveId, archive, name);
    }

    @Override
    protected synchronized Enumeration<URL> findResources(String name) {
        URL resource = findResource(name);
        if (resource == null) {
            return Collections.emptyEnumeration();
        }
        return Collections.enumeration(List.of(resource));
    }

    /**
     * 优先获取插件自身资源。
     */
    @Override
    public synchronized URL getResource(String name) {
        URL resource = findResource(name);
        if (resource != null) {
            return resource;
        }
        return getParent().getResource(name);
    }

    /**
     * 获取插件和宿主中的全部同名资源。
     */
    @Override
    public synchronized Enumeration<URL> getResources(String name) throws IOException {
        Set<URL> resources = new LinkedHashSet<>();
        findResources(name).asIterator().forEachRemaining(resources::add);
        getParent().getResources(name).asIterator().forEachRemaining(resources::add);
        return Collections.enumeration(resources);
    }

    @Override
    public synchronized InputStream getResourceAsStream(String name) {
        if (!closed) {
            InputStream input = archive.openResource(name);
            if (input != null) {
                return input;
            }
        }
        return getParent().getResourceAsStream(name);
    }

    /**
     * 获取插件自身资源，不回退到宿主资源。
     */
    public synchronized InputStream openOwnResource(String name) {
        if (closed) {
            throw new IllegalStateException("插件类加载器已经关闭");
        }
        return archive.openResource(name);
    }

    /**
     * 判断类是否存在于插件自己的归档中。
     */
    public synchronized boolean containsOwnClass(String name) {
        return !closed && !isParentOnly(name) && archive.containsClass(name);
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    /**
     * 释放插件类加载器持有的内存归档。
     */
    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        archive.close();
    }

    private void ensureOpen(String name) throws ClassNotFoundException {
        if (closed) {
            throw new ClassNotFoundException("插件类加载器已经关闭：" + name);
        }
    }
}
