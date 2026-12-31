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
    private List<String> exportedPackages = List.of();
    private PluginApiImports apiImports = PluginApiImports.empty();
    private boolean apiConfigured;
    private boolean classLoadingStarted;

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
        classLoadingStarted = true;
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
     * 根据插件依赖关系加载尚未定义的类.
     */
    private Class<?> loadUnresolvedClass(String name) throws ClassNotFoundException {
        if (isParentOnly(name)) {
            return getParent().loadClass(name);
        }
        var provider = apiImports.findProvider(name);
        if (provider.isPresent()) {
            return provider.get().loadClass(name);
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
        if (closed) {
            return null;
        }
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
        if (closed) {
            return Collections.emptyEnumeration();
        }
        Set<URL> resources = new LinkedHashSet<>();
        findResources(name).asIterator().forEachRemaining(resources::add);
        getParent().getResources(name).asIterator().forEachRemaining(resources::add);
        return Collections.enumeration(resources);
    }

    @Override
    public synchronized InputStream getResourceAsStream(String name) {
        if (closed) {
            return null;
        }
        InputStream input = archive.openResource(name);
        if (input != null) {
            return input;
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
        apiImports = PluginApiImports.empty();
        exportedPackages = List.of();
        archive.close();
    }

    private void ensureOpen(String name) throws ClassNotFoundException {
        if (closed) {
            throw new ClassNotFoundException("插件类加载器已经关闭：" + name);
        }
    }


    /**
     * 配置插件API导入与导出关系.
     * 必须在定义任何插件类之前执行.
     * @param exports 本插件导出包
     * @param imports 依赖插件API
     */
    public synchronized void configureApi(List<String> exports, PluginApiImports imports) {
        if (closed || apiConfigured || classLoadingStarted) {
            throw new IllegalStateException("当前类加载器不允许重新配置API");
        }
        List<String> checkedExports = List.copyOf(exports);
        PluginApiImports checkedImports = Objects.requireNonNull(imports);
        checkedImports.validateOwnExports(checkedExports);
        for (String entry : archive.getEntryNames()) {
            if (!entry.endsWith(".class")) {
                continue;
            }
            String className = entry.substring(0, entry.length() - ".class".length()).replace('/', '.');
            if (checkedImports.findProvider(className).isPresent()) {
                throw new IllegalArgumentException("插件重复打包了依赖API类: " + className);
            }
            if (checkedExports.stream().anyMatch(name -> className.startsWith(name + "."))) {
                if (getParent().getResource(entry) != null) {
                    throw new IllegalArgumentException("导出API与宿主类型冲突: " + className);
                }
            }
        }
        for (String exported : checkedExports) {
            String prefix = exported.replace('.', '/') + "/";
            boolean exists = archive.getEntryNames().stream().anyMatch(name -> name.startsWith(prefix) && name.endsWith(".class"));
            if (!exists) {
                throw new IllegalArgumentException("导出API包不存在: " + exported);
            }
        }
        this.exportedPackages = checkedExports;
        this.apiImports = checkedImports;
        this.apiConfigured = true;
    }

    /**
     * 加载当前插件明确导出的API类.
     * @param name 类全限定名
     * @return API类型
     * @throws ClassNotFoundException API不存在或未导出
     */
    public synchronized Class<?> loadExportedClass(String name) throws ClassNotFoundException {
        ensureOpen(name);
        if (!isExportedClass(name) || !containsOwnClass(name)) {
            throw new ClassNotFoundException("当前插件未导出指定API类: " + name);
        }
        Class<?> type = loadClass(name, false);
        if (type.getClassLoader() != this) {
            throw new ClassNotFoundException("导出API不是由当前插件定义: " + name);
        }
        return type;
    }

    /**
     * 判断指定类是否位于当前插件的导出范围内.
     * @param name 类全限定名
     * @return 是否导出
     */
    public synchronized boolean isExportedClass(String name) {
        return !closed && !isParentOnly(name) && exportedPackages.stream().anyMatch(item -> name.startsWith(item + "."));
    }

    /**
     * 判断扩展接口是否为当前插件可使用的API类型.
     * @param type API类型
     * @return 是否可使用
     */
    public synchronized boolean canAccessApiType(Class<?> type) {
        if (closed) {
            return false;
        }
        if (type.getClassLoader() == this) {
            return isExportedClass(type.getName());
        }
        return apiImports.containsType(type);
    }

}
