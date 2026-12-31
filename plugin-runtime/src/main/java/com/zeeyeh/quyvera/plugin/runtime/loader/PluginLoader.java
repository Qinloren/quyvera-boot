package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifestReader;
import com.zeeyeh.quyvera.plugin.runtime.registry.DefaultPatchRegistrar;
import com.zeeyeh.quyvera.plugin.runtime.validation.PluginMetadataValidator;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.api.QuyveraPlugin;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchProvider;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * 先加载PatchProvider，插件主类仅在正式激活阶段实例化.
 * @author Qinloren
 * @date 2026/12/30 13:12
 */
public final class PluginLoader {

    /**
     * 已读取转换规则的插件加载器。
     *
     * @param classLoader 插件内存类加载器
     * @param manifest 已验证的插件描述信息
     * @param patches 插件转换规则
     */
    public record Prepared(MemoryPluginClassLoader classLoader, PluginManifest manifest, List<PatchDefinition> patches) implements AutoCloseable {

        public Prepared {
            Objects.requireNonNull(classLoader);
            Objects.requireNonNull(manifest);
            patches = List.copyOf(patches);
        }

        @Override
        public void close() throws IOException {
            classLoader.close();
        }
    }

    private final PluginPackagePreparer packagePreparer;
    private final PluginManifestReader manifestReader;

    /**
     * 创建插件加载器。
     *
     * @param hostLoader 宿主类加载器
     * @param packageManager QYP分发包管理器
     */
    public PluginLoader(ClassLoader hostLoader, QypPackageManager packageManager) {
        this.packagePreparer = new PluginPackagePreparer(packageManager, hostLoader);
        this.manifestReader = new PluginManifestReader();
    }

    /**
     * 读取并验证插件描述信息，不实例化任何插件类。
     * @param packagePath 加密QYP分发包路径
     * @return 已验证的插件描述信息
     * @throws IOException 插件包读取失败
     */
    public PluginManifest readManifest(Path packagePath) throws IOException {
        try (PreparedPluginPackage prepared = packagePreparer.prepare(packagePath)) {
            PluginManifest manifest = readVerifiedManifest(prepared);
            validateOwnEntries(prepared.classLoader(), manifest);
            return manifest;
        }
    }

    public Prepared prepare(Path packagePath, PluginManifest manifest) throws Exception {
        if (!manifest.dependencies().isEmpty()) {
            throw new IllegalArgumentException("依赖插件必须提供API导入关系");
        }
        return prepare(packagePath, manifest, PluginApiImports.empty());
    }

    /**
     * 准备插件内存类加载器及转换规则.
     *
     * @param packagePath 加密QYP分发包路径
     * @param manifest 已发现的插件描述信息
     * @param imports 插件API导入关系
     * @return 插件加载准备结果
     * @throws Exception 插件准备失败
     */
    public Prepared prepare(Path packagePath, PluginManifest manifest, PluginApiImports imports) throws Exception {
        Objects.requireNonNull(manifest, "插件描述信息不能为空");
        Objects.requireNonNull(imports, "插件API导入关系不能为空");
        PreparedPluginPackage preparedPackage = packagePreparer.prepare(packagePath);
        MemoryPluginClassLoader loader = preparedPackage.classLoader();
        try {
            PluginManifest verifiedManifest = readVerifiedManifest(preparedPackage);
            validateManifest(manifest, verifiedManifest);
            validateOwnEntries(loader, verifiedManifest);
            loader.configureApi(verifiedManifest.exports(), imports);
            List<PatchDefinition> patches = preparePatches(loader, verifiedManifest);
            return new Prepared(loader, verifiedManifest, patches);
        } catch (Exception | Error e) {
            try {
                preparedPackage.close();
            } catch (RuntimeException | Error close) {
                e.addSuppressed(close);
            }
            throw e;
        }
    }


    /**
     * 实例化插件主类。
     *
     * @param prepared 插件加载准备结果
     * @param manifest 插件描述信息
     * @return 插件主类实例
     * @throws Exception 插件实例化失败
     */
    public QuyveraPlugin instantiateMain(Prepared prepared, PluginManifest manifest) throws Exception {
        Objects.requireNonNull(prepared);
        Objects.requireNonNull(manifest);
        validateManifest(manifest, prepared.manifest());
        MemoryPluginClassLoader loader = prepared.classLoader();
        return withLoader(loader, () -> {
            PluginMeta meta = prepared.manifest().pluginMeta();
            Class<? extends QuyveraPlugin> type = resolveEntryClass(loader, meta.mainClass(), QuyveraPlugin.class);
            return constructEntry(type, new Class<?>[]{PluginMeta.class}, meta);
        });
    }

    /**
     * 读取内部插件描述文件并校验内外元数据。
     */
    private PluginManifest readVerifiedManifest(PreparedPluginPackage prepared) throws IOException {
        PluginManifest manifest;
        try (InputStream input = prepared.classLoader().openOwnResource(PluginManifestReader.MANIFEST_PATH)) {
            manifest = manifestReader.read(input);
        }
        PluginMetadataValidator.validate(prepared.manifest().plugin(), manifest.pluginMeta());
        return manifest;
    }

    /**
     * 检查当前插件描述信息是否与之前发现的信息一致。
     */
    private static void validateManifest(PluginManifest expected, PluginManifest actual) {
        PluginMetadataValidator.validate(expected.pluginMeta(), actual.pluginMeta());
        if (!expected.patchProviders().equals(actual.patchProviders())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PATCH_PROVIDER_DECLARATION_CHANGED);
        }
        if (!expected.dependencies().equals(actual.dependencies())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_DECLARATION_CHANGED);
        }
        if (!expected.defaultConfig().equals(actual.defaultConfig())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DEFAULT_CONFIG_CHANGED);
        }
        if (!expected.exports().equals(actual.exports())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.API_EXPORT_DECLARATION_CHANGED);
        }
    }

    /**
     * 检查插件入口是否存在于自身归档
     * 此阶段仅检查类文件是否存在，不定义插件主类。
     */
    private static void validateOwnEntries(MemoryPluginClassLoader loader, PluginManifest manifest) {
        validateOwnClass(loader, manifest.pluginMeta().mainClass());
        for (String name : manifest.patchProviders()) {
            validateOwnClass(loader, name);
        }
    }

    private static void validateOwnClass(MemoryPluginClassLoader loader, String name) {
        if (!loader.containsOwnClass(name)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_NOT_FOUND, "入口类必须存在于当前插件归档中: " + name);
        }
    }

    /**
     * 实例化PatchProvider并收集字节码转换规则。
     */

    private static List<PatchDefinition> preparePatches(MemoryPluginClassLoader loader, PluginManifest manifest) throws Exception {
        var registrar = new DefaultPatchRegistrar();
        withLoader(loader, () -> {
            for (String name : manifest.patchProviders()) {
                PatchProvider provider = instantiate(loader, name, PatchProvider.class);
                try {
                    provider.register(registrar);
                } catch (PluginRuntimeException | QypPackageException e) {
                    throw e;
                } catch (IllegalArgumentException e) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PATCH_DEFINITION, "PatchProvider注入规则不合法: " + name, e);
                } catch (RuntimeException | LinkageError e) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.PATCH_PROVIDER_REGISTER_FAILED, "PatchProvider注册失败: " + name, e);
                }
            }
            return null;
        });
        return registrar.freeze();
    }


    /**
     * 实例化使用公开无参构造方法的插件入口类。
     */
    private static <T> T instantiate(MemoryPluginClassLoader loader, String name, Class<T> contract) {
        Class<? extends T> type = resolveEntryClass(loader, name, contract);
        return constructEntry(type, new Class<?>[0]);
    }


    /**
     * 加载并校验插件入口类。
     *
     * @param loader 插件类加载器
     * @param name 入口类名称
     * @param contract 入口类必须满足的类型契约
     * @param <T> 入口类型
     * @return 已校验的入口类
     */
    private static <T> Class<? extends T> resolveEntryClass(MemoryPluginClassLoader loader, String name, Class<T> contract) {
        validateOwnClass(loader, name);
        Class<?> type;
        try {
            type = Class.forName(name, false, loader);
        } catch (ClassNotFoundException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_NOT_FOUND, "无法加载插件入口类: " + name, e);
        } catch (LinkageError e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_LINKAGE_FAILED, "插件入口类链接失败: " + name, e);
        }
        if (type.getClassLoader() != loader) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ENTRY_CLASS_NOT_OWNED, "入口类必须由当前插件定义: " + name);
        }
        if (!contract.isAssignableFrom(type)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ENTRY_CONTRACT_MISMATCH, "插件入口类必须继承或实现 " + contract.getName() + ": " + name);
        }
        int modifiers = type.getModifiers();
        if (!Modifier.isPublic(modifiers) || Modifier.isAbstract(modifiers) || type.isInterface()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ENTRY_CLASS_NOT_INSTANTIABLE, "插件入口必须为公开的非抽象类: " + name);
        }
        return type.asSubclass(contract);
    }


    /**
     * 在指定线程上下文类加载器下执行操作。
     */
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


    /**
     * 使用指定的公开构造方法创建插件入口实例。
     *
     * @param type 插件入口类型
     * @param parameterTypes 构造方法参数类型
     * @param arguments 构造方法参数
     * @param <T> 实例类型
     * @return 插件入口实例
     */
    private static <T> T constructEntry(Class<? extends T> type, Class<?>[] parameterTypes, Object... arguments) {
        Constructor<? extends T> constructor;
        try {
            constructor = type.getConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONSTRUCTOR_INVALID, "插件入口类缺少合法构造方法: " + type.getName(), e);
        } catch (SecurityException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONSTRUCTOR_ACCESS_FAILED, e);
        } catch (LinkageError e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_LINKAGE_FAILED, e);
        }
        try {
            return constructor.newInstance(arguments);
        } catch (IllegalAccessException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONSTRUCTOR_ACCESS_FAILED, e);
        } catch (InstantiationException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ENTRY_CLASS_NOT_INSTANTIABLE, e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Error error && !(error instanceof LinkageError)) {
                throw error;
            }
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONSTRUCTOR_EXECUTION_FAILED, "插件入口类构造方法执行失败: " + type.getName(), cause == null ? e : cause);
        } catch (ExceptionInInitializerError e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_INITIALIZATION_FAILED, e);
        } catch (LinkageError e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLASS_LINKAGE_FAILED, e);
        }
    }

}