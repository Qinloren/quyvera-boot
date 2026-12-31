package com.zeeyeh.quyvera.plugin.runtime;

import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;
import com.zeeyeh.quyvera.plugin.runtime.config.DefaultPluginConfig;
import com.zeeyeh.quyvera.plugin.runtime.config.PluginConfigManager;
import com.zeeyeh.quyvera.plugin.runtime.config.PluginConfigSnapshot;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.context.DefaultPluginContext;
import com.zeeyeh.quyvera.plugin.runtime.discovery.PluginScanner;
import com.zeeyeh.quyvera.plugin.runtime.event.DefaultPluginEventBus;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.extension.DefaultExtensionRegistry;
import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginApiExport;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginApiImports;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginLoader;
import com.zeeyeh.quyvera.plugin.runtime.logging.DefaultPluginLogger;
import com.zeeyeh.quyvera.plugin.runtime.logging.RuntimePluginLogger;
import com.zeeyeh.quyvera.plugin.runtime.logging.SafePluginLogPublisher;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifestReader;
import com.zeeyeh.quyvera.plugin.runtime.storage.*;
import com.zeeyeh.quyvera.plugin.runtime.transform.PatchCoordinator;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginConfigChangedEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEvent;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionPoint;
import com.zeeyeh.quyvera.plugin.sdk.lifecycle.PluginState;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogType;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;
import com.zeeyeh.quyvera.plugin.weaver.instrumentation.InstrumentationProvider;
import com.zeeyeh.quyvera.plugin.weaver.instrumentation.TransformerInstaller;
import com.zeeyeh.quyvera.plugin.weaver.registry.TransformPlanRegistry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Quyvera插件运行时。单宿主实例管理，不依赖Spring或数据库.
 * 必须通过-javaagent启动；启停管理操作串行，不能在插件回调内同步发起。
 * @author Qinloren
 * @date 2026/12/30 13:15
 */
public final class PluginRuntime implements AutoCloseable {
    /**
     * 对外公开的安装状态快照.
     * @param pluginMeta 插件元数据
     * @param state 插件状态
     * @param error 错误信息
     * @param jar 插件JAR文件路径
     */
    public record PluginInfo(PluginMeta pluginMeta, PluginState state, String error, Path jar) {
    }

    @FunctionalInterface
    private interface Operation<T> {
        T run() throws Exception;
    }

    @FunctionalInterface
    private interface ConfigOperation {
        PluginConfigSnapshot execute(Path directory, Map<String, Object> defaults);
    }

    private static final AtomicReference<PluginRuntime> ACTIVE_RUNTIME = new AtomicReference<>();
    private Path root;
    private final String apiVersion;
    private final Duration drainTimeout;
    private final PluginManifestReader reader = new PluginManifestReader();
    private final PluginConfigManager configManager = new PluginConfigManager(reader);
    private final ClassLoader hostLoader;
    private final char[] keystorePassword;
    private PluginScanner scanner;
    private PluginLoader loader;
    private PluginKeyCodec keyCodec;
    private PluginKeyStorage keyStorage;
    private PluginTrustStorage trustStorage;
    private PluginPackageStorage packageStorage;
    private PluginStorageRegistry storageRegistry;
    private PluginStorageLock storageLock;
    private final DefaultPluginEventBus events = new DefaultPluginEventBus();
    private final DefaultExtensionRegistry extensions;
    private final TransformerInstaller installer;
    private final PatchCoordinator coordinator;
    private final Map<String, PluginInstance> plugins = new ConcurrentHashMap<>();
    private final List<String> activationOrder = new ArrayList<>();
    private final LinkedHashSet<String> desiredEnabled = new LinkedHashSet<>();
    private final ReentrantLock managementLock = new ReentrantLock();
    private final SafePluginLogPublisher logPublisher;
    private final RuntimePluginLogger runtimeLogger;
    private boolean initialized;
    private boolean scanned;
    private boolean startupPending;
    private boolean startupHandled;
    private boolean closed;


    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, char[] keystorePassword) {
        this(pluginsDirectory, hostAnchor, apiVersion, Duration.ofSeconds(15), keystorePassword, PluginLogSink.noop());
    }

    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, Duration drainTimeout, char[] keystorePassword) {
        this(pluginsDirectory, hostAnchor, apiVersion, drainTimeout, keystorePassword, PluginLogSink.noop());
    }

    /**
     * 创建支持结构化日志的插件运行时。
     *
     * @param pluginsDirectory 插件目录
     * @param hostAnchor 宿主锚点类
     * @param apiVersion 宿主API版本
     * @param keystorePassword 密钥库密码
     * @param logSink 日志接收器
     */
    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, char[] keystorePassword, PluginLogSink logSink) {
        this(pluginsDirectory, hostAnchor, apiVersion, Duration.ofSeconds(15), keystorePassword, logSink);
    }

    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, Duration drainTimeout, char[] keystorePassword, PluginLogSink logSink) {
        this.logPublisher = new SafePluginLogPublisher(logSink);
        this.runtimeLogger = new RuntimePluginLogger(logPublisher);
        this.root = Objects.requireNonNull(pluginsDirectory).toAbsolutePath().normalize();
        Objects.requireNonNull(hostAnchor);
        this.apiVersion = Objects.requireNonNull(apiVersion).trim();
        if (this.apiVersion.isEmpty()) {
            throw new IllegalArgumentException("API版本不能为空");
        }
        this.drainTimeout = Objects.requireNonNull(drainTimeout);
        if (drainTimeout.isNegative() || drainTimeout.isZero()) {
            throw new IllegalArgumentException("等待时间必须大于0");
        }
        if (keystorePassword == null || keystorePassword.length == 0) {
            throw new IllegalArgumentException("插件密钥库密码不能为空");
        }
        this.hostLoader = Objects.requireNonNull(hostAnchor.getClassLoader(), "宿主不能由Bootstrap Loader加载");
        if (!hostAnchor.getName().startsWith("com.zeeyeh.quyvera.") || hostAnchor.getName().startsWith("com.zeeyeh.quyvera.plugin.")) {
            throw new IllegalArgumentException("hostAnchor必须是Quyvera实际宿主业务类");
        }
        var source = Objects.requireNonNull(hostAnchor.getProtectionDomain().getCodeSource(), "宿主缺少CodeSource");
        this.extensions = new DefaultExtensionRegistry(hostLoader);
        this.installer = new TransformerInstaller(InstrumentationProvider.getInstrumentation(), new TransformPlanRegistry(), hostLoader, Objects.requireNonNull(source.getLocation()));
        this.installer.setLogSink(logSink);
        this.coordinator = new PatchCoordinator(installer);
        this.keystorePassword = keystorePassword.clone();

    }

    public void initialize() {
        manage(() -> {
            if (initialized) {
                return null;
            }
            if (!ACTIVE_RUNTIME.compareAndSet(null, this)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.RUNTIME_ALREADY_INITIALIZED);
            }
            try {
                try {
                    root = StorageFileUtil.initializeDirectory(root);
                    root = root.toRealPath();
                    initializeStorage();
                } catch (IOException e) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_INITIALIZATION_FAILED, e);
                }
                installer.install();
                initialized = true;
                Arrays.fill(keystorePassword, '\0');
                return null;
            } catch (Exception | Error e) {
                try {
                    closeStorage();
                } catch (RuntimeException cleanup) {
                    e.addSuppressed(cleanup);
                } finally {
                    ACTIVE_RUNTIME.compareAndSet(this, null);
                }
                throw e;
            }
        });
    }


    /**
     * 初始化插件分发包及密钥持久化组件。
     */
    private void initializeStorage() throws IOException {
        storageLock = PluginStorageLock.acquire(root);
        CryptoRegistry cryptoRegistry = CryptoRegistry.createDefault();
        keyCodec = new PluginKeyCodec(cryptoRegistry);
        keyStorage = new PluginKeyStorage(root, keystorePassword);
        trustStorage = new PluginTrustStorage(root, keyCodec);
        QypPackageManager packageManager = new QypPackageManager(cryptoRegistry, keyStorage, trustStorage);
        packageStorage = new PluginPackageStorage(root, packageManager);
        storageRegistry = new PluginStorageRegistry(root);
        loader = new PluginLoader(hostLoader, packageManager);
        scanner = new PluginScanner(storageRegistry, packageStorage, loader);
        List<Path> orphanPackages = packageStorage.findOrphanPackages(storageRegistry.list());
        if (!orphanPackages.isEmpty()) {
            System.getLogger(PluginRuntime.class.getName()).log(System.Logger.Level.WARNING, "检测到未被注册表引用的QYP文件，数量: {0}", orphanPackages.size());
        }
    }

    /**
     * 释放插件持久化存储组件。
     */
    private void closeStorage() {
        try {
            if (keyStorage != null) {
                keyStorage.close();
            }
        } finally {
            scanner = null;
            loader = null;
            packageStorage = null;
            storageRegistry = null;
            trustStorage = null;
            keyStorage = null;
            keyCodec = null;
            if (storageLock != null) {
                try {
                    storageLock.close();
                } catch (IOException e) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_CLOSE_FAILED, e);
                } finally {
                    storageLock = null;
                }
            }
        }
    }


    /**
     * 根据持久化记录发现已安装的QYP插件，暂不执行插件代码。
     *
     * @return 插件列表
     */
    public List<PluginInfo> loadAll() {
        return manage(() -> {
            requireInitialized();
            if (scanned) {
                return listPlugins();
            }
            Map<String, PluginInstance> discovered = new HashMap<>();
            for (var candidate : scanner.scan()) {
                var instance = new PluginInstance(candidate.jar(), candidate.manifest());
                if (discovered.putIfAbsent(instance.id(), instance) != null) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.DUPLICATE_PLUGIN_ID, "扫描到重复的插件ID: " + instance.id());
                }
            }
            Set<String> saved = readDesiredEnabled(discovered);
            plugins.putAll(discovered);
            desiredEnabled.addAll(saved);
            scanned = true;
            return listPlugins();
        });
    }


    /**
     * 读取并校验持久化插件启用清单。
     * @param discovered 已发现的插件
     * @return 期望启用的插件ID集合
     */
    private Set<String> readDesiredEnabled(Map<String, PluginInstance> discovered) {
        Path enabled = root.resolve(PluginStorageConstants.ENABLED_FILE);
        Set<String> saved = new LinkedHashSet<>();
        if (Files.notExists(enabled, LinkOption.NOFOLLOW_LINKS)) {
            return saved;
        }
        if (!Files.isRegularFile(enabled, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_ENABLED_FILE);
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(enabled, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.ENABLED_FILE_READ_FAILED, e);
        }
        for (String line : lines) {
            String id = line.trim();
            if (id.isEmpty() || id.startsWith("#")) {
                continue;
            }
            try {
                PluginManifest.validateId(id);
            } catch (IllegalArgumentException e) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_ENABLED_PLUGIN_ID, e);
            }
            if (!discovered.containsKey(id)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.ENABLED_PLUGIN_NOT_FOUND, "启用清单引用不存在的插件: " + id);
            }
            saved.add(id);
        }
        return saved;
    }


    /**
     * 启动第一阶段：依赖排序、加载Provider、编织字节码。
     * Bridge暂不接受回调。
     */
    public void prepareStartup() {
        manage(() -> {
            requireScanned();
            if (startupHandled) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_ALREADY_COMPLETED);
            }
            if (startupPending) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_ALREADY_PREPARED);
            }
            if (!activationOrder.isEmpty()) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_ACTIVATION_PENDING);
            }
            List<PluginInstance> order = startupOrder();
            startupPending = true;
            PluginInstance current = null;
            try {
                for (PluginInstance instance : order) {
                    current = instance;
                    prepare(instance);
                }
            } catch (Exception | LinkageError failure) {
                cleanupStartup(failure);
                if (current != null) {
                    current.state = PluginState.FAILED;
                    current.error = describe(failure);
                }
                startupPending = false;
                throw failure;
            }
            return null;
        });
    }


    /**
     * 启动第二阶段：按依赖顺序执行onLoad/onEnable，
     * 成功后开放各自的回调。
     */
    public void activatePrepared() {
        manage(() -> {
            requireScanned();
            if (startupHandled) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_ALREADY_COMPLETED);
            }
            if (!startupPending) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_NOT_PREPARED);
            }
            PluginInstance current = null;
            try {
                for (String id : List.copyOf(activationOrder)) {
                    current = requirePlugin(id);
                    runLifecycle(current);
                    open(current);
                }
                startupHandled = true;
                startupPending = false;
            } catch (Exception | LinkageError failure) {
                cleanupStartup(failure);
                if (current != null) {
                    current.state = PluginState.FAILED;
                    current.error = describe(failure);
                }
                startupPending = false;
                throw failure;
            }
            return null;
        });
    }


    /**
     * 无Spring依赖的插件可在宿主入口一次性启用.
     */
    public void startEnabled() {
        prepareStartup();
        activatePrepared();
    }



    /**
     * 安装加密QYP分发包。
     * 安装期间验证签名、解密载荷及描述信息，但不自动启用。
     *
     * @param externalPackage 外部QYP文件路径
     * @return 插件安装信息
     */
    public PluginInfo install(Path externalPackage) {
        return manage(() -> {
            long startTime = System.nanoTime();
            PluginMeta logMeta = null;
            requireOperational();
            PluginStorageEntry entry;
            try {
                entry = packageStorage.store(externalPackage);
            } catch (IOException e) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_STORE_FAILED, e);
            }
            boolean committed = false;
            try {
                String id = entry.pluginId();
                if (plugins.containsKey(id) || storageRegistry.contains(id)) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ALREADY_INSTALLED, "插件已安装: " + id);
                }
                Path packagePath = packageStorage.resolve(entry);
                PluginManifest manifest = loader.readManifest(packagePath);
                logMeta = manifest.pluginMeta();
                validateStorageEntry(entry, manifest);
                checkApi(manifest);
                PluginInstance instance = new PluginInstance(packagePath, manifest);
                try {
                    storageRegistry.register(entry);
                } catch (IOException e) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_REGISTRY_WRITE_FAILED, e);
                }
                committed = true;
                plugins.put(id, instance);
                runtimeLogger.success(logMeta, PluginLogType.INSTALL, "安装插件成功", startTime);
                return info(instance);
            } catch (Exception | Error failure) {
                if (!committed) {
                    try {
                        packageStorage.delete(entry);
                    } catch (Exception cleanup) {
                        failure.addSuppressed(cleanup);
                    }
                }
                runtimeLogger.failure(logMeta, PluginLogType.INSTALL, "安装插件失败", startTime, failure);
                throw failure;
            }
        });
    }


    /**
     * 校验持久化安装记录与实际插件描述是否一致。
     *
     * @param entry 插件存储记录
     * @param manifest 插件描述信息
     */
    private static void validateStorageEntry(PluginStorageEntry entry, PluginManifest manifest) {
        PluginMeta meta = manifest.pluginMeta();
        if (!entry.pluginId().equals(meta.id())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_PLUGIN_ID_MISMATCH, "记录ID: " + entry.pluginId() + "，实际ID: " + meta.id());
        }
        if (!entry.version().equals(meta.version())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_PLUGIN_VERSION_MISMATCH, "记录版本: " + entry.version() + "，实际版本: " + meta.version());
        }
    }


    /**
     * 启用插件。
     *
     * @param id 插件ID
     */
    public void enable(String id) {
        manage(() -> {
            requireOperational();
            PluginInstance instance = requirePlugin(id);
            if (instance.state == PluginState.ENABLED) {
                return null;
            }
            if (instance.activation != null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_ACTIVATION_PENDING);
            }
            requireEnabledDependencies(instance);
            try {
                prepare(instance);
                runLifecycle(instance);
                Set<String> next = new LinkedHashSet<>(desiredEnabled);
                next.add(id);
                saveDesired(next);
                open(instance);
            } catch (Exception | LinkageError failure) {
                if (instance.activation != null) {
                    try {
                        stop(instance);
                    } catch (Exception | LinkageError cleanup) {
                        failure.addSuppressed(cleanup);
                    }
                }
                RuntimeException exception = wrapOperationFailure(PluginRuntimeErrorCode.PLUGIN_ENABLE_FAILED, failure);
                instance.state = PluginState.FAILED;
                instance.error = describe(exception);
                throw exception;
            }
            return null;
        });
    }

    /**
     * 禁用插件.
     * @param id 插件ID
     */
    public void disable(String id) {
        manageLogged(id, PluginLogType.DISABLE, "禁用插件", () -> {
                    requireOperational();
                    disableInternal(requirePlugin(id));
                    return null;
                });
    }



    private void disableInternal(PluginInstance instance) throws Exception {
        String id = instance.id();
        // 已启用或待启用的依赖者必须先停掉。
        for (PluginInstance other : plugins.values()) {
            if (!other.id().equals(id) && (other.activation != null || desiredEnabled.contains(other.id())) && other.manifest.dependencies().containsKey(id)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_IN_USE, "请先禁用依赖此插件的 " + other.id());
            }
        }
        Set<String> old = new LinkedHashSet<>(desiredEnabled);
        Set<String> next = new LinkedHashSet<>(old);
        next.remove(id);
        if (!next.equals(old)) {
            saveDesired(next);
        }
        try {
            if (instance.activation != null) {
                stop(instance);
            } else {
                instance.state = PluginState.DISABLED;
                instance.error = null;
            }
        } catch (Exception | LinkageError failure) {
            // 激活仍在内存时恢复启用清单；
            // 如果已经释放则维持禁用。
            if (instance.activation != null && !desiredEnabled.equals(old)) {
                try {
                    saveDesired(old);
                } catch (Exception e) {
                    failure.addSuppressed(e);
                }
            }
            throw wrapOperationFailure(PluginRuntimeErrorCode.PLUGIN_DISABLE_FAILED, failure);
        }
    }




    /**
     * 禁用并卸载插件。
     * 保留插件运行数据、配置文件及已导入的密钥。
     *
     * @param id 插件ID
     */
    public void uninstall(String id) {
        manage(() -> {
            requireOperational();
            PluginInstance instance = requirePlugin(id);
            PluginStorageEntry entry = storageRegistry.find(id)
                    .orElseThrow(() -> new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_ENTRY_NOT_FOUND, "插件存储记录不存在: " + id));
            if (!packageStorage.resolve(entry).equals(instance.jar)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.STORAGE_PLUGIN_PATH_MISMATCH, "插件存储记录与运行时路径不一致: " + id);
            }
            disableInternal(instance);
            if (instance.activation != null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_STILL_ACTIVE, "插件激活实例尚未释放: " + id);
            }
            try {
                storageRegistry.remove(id);
            } catch (IOException e) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_REGISTRY_REMOVE_FAILED, e);
            }
            instance.state = PluginState.UNLOADED;
            plugins.remove(id, instance);
            try {
                packageStorage.delete(entry);
            } catch (IOException e) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_PACKAGE_DELETE_FAILED, "插件已从注册表卸载，但残留QYP文件清理失败: " + id, e);
            }
            return null;
        });
    }



    public List<PluginInfo> listPlugins() {
        return plugins.values().stream().sorted(Comparator.comparing(PluginInstance::id)).map(PluginRuntime::info)
            .toList();
    }

    public Optional<PluginInfo> getPlugin(String id) {
        return Optional.ofNullable(plugins.get(id)).map(PluginRuntime::info);
    }

    public void publish(PluginEvent event) {
        events.publish(event);
    }

    public <T extends ExtensionPoint> List<T> getExtensions(Class<T> type) {
        return extensions.getExtensions(type);
    }

    public boolean isWeaverBroken() {
        return installer.isBroken();
    }



    /**
     * 关闭插件运行时。
     * 不修改启用清单，下次启动恢复原先期望状态。
     */
    public void shutdown() {
        if (CallbackGate.inCallback() || managementLock.isHeldByCurrentThread()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.REENTRANT_SHUTDOWN);
        }
        managementLock.lock();
        try {
            if (closed) {
                return;
            }
            Throwable failure = null;
            for (String id : List.copyOf(activationOrder).reversed()) {
                PluginInstance instance = requirePlugin(id);
                try {
                    stop(instance);
                } catch (Exception | LinkageError e) {
                    failure = append(failure, e);
                    if (instance.activation != null) {
                        throw wrapOperationFailure(PluginRuntimeErrorCode.PLUGIN_SHUTDOWN_FAILED, failure);
                    }
                }
            }
            try {
                if (installer.isInstalled() && !installer.uninstall()) {
                    throw new PluginRuntimeException(PluginRuntimeErrorCode.TRANSFORMER_UNINSTALL_FAILED);
                }
            } catch (RuntimeException | LinkageError e) {
                failure = append(failure, e);
                throw wrapOperationFailure(PluginRuntimeErrorCode.PLUGIN_SHUTDOWN_FAILED, failure);
            }
            try {
                closeStorage();
            } catch (RuntimeException e) {
                failure = append(failure, e);
            } finally {
                Arrays.fill(keystorePassword, '\0');
                closed = true;
                ACTIVE_RUNTIME.compareAndSet(this, null);
            }
            if (failure != null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_SHUTDOWN_FAILED, failure);
            }
        } finally {
            managementLock.unlock();
        }
    }

    @Override
    public void close() {
        shutdown();
    }

    private void prepare(PluginInstance instance) throws Exception {
        executeLogged(instance.manifest.pluginMeta(), PluginLogType.LOAD, "准备插件运行环境", () -> {
                    prepareInternal(instance);
                    return null;
                });
    }

    private void prepareInternal(PluginInstance instance) throws Exception {
        checkApi(instance.manifest);
        Path dataDirectory = resolveDataDirectory(instance.id());
        PluginConfigSnapshot snapshot = configManager.initialize(dataDirectory, instance.manifest.defaultConfig());
        Map<String, Object> config = snapshot.effectiveConfig();
        PluginApiImports imports = resolveApiImports(instance);
        PluginLoader.Prepared prepared = loader.prepare(instance.jar, instance.manifest, imports);
        String token = UUID.randomUUID().toString();
        CallbackGate gate = new CallbackGate(prepared.classLoader());
        var context = new DefaultPluginContext(
                token,
                instance.manifest.pluginMeta(),
                new DefaultPluginLogger(instance.id(), instance.manifest.pluginMeta().version(), logPublisher),
                new DefaultPluginConfig(config), gate, events, extensions, prepared.classLoader());
        try {
            coordinator.add(token, context, gate, prepared.patches());
            instance.activation = new PluginInstance.Activation(token, prepared, gate, context);
            activationOrder.add(instance.id());
            instance.state = PluginState.LOADED;
            instance.error = null;
        } catch (RuntimeException | LinkageError e) {
            context.close();
            try {
                prepared.close();
            } catch (Exception close) {
                e.addSuppressed(close);
            }
            instance.state = PluginState.FAILED;
            instance.error = describe(e);
            throw e;
        }
    }

    /**
     * 获取指定插件的独立运行数据目录。
     *
     * @param pluginId 插件ID
     * @return 插件数据目录
     */
    private Path resolveDataDirectory(String pluginId) {
        PluginManifest.validateId(pluginId);
        try {
            Path dataRoot = StorageFileUtil.initializeDirectory(root.resolve(PluginStorageConstants.DATA_DIRECTORY));
            String directoryName = DigestUtil.sha256Hex(pluginId.getBytes(StandardCharsets.UTF_8));
            return StorageFileUtil.initializeDirectory(dataRoot.resolve(directoryName));
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_DATA_DIRECTORY_FAILED, e);
        }
    }


    private void runLifecycle(PluginInstance instance) throws Exception {
        var a = Objects.requireNonNull(instance.activation);
        PluginMeta meta = instance.manifest.pluginMeta();
        a.main = loader.instantiateMain(a.prepared, instance.manifest);
        PluginLoader.withLoader(a.prepared.classLoader(), () -> {
            a.loadAttempted = true;
            executeLifecycle(
                    meta,
                    PluginLogType.LOAD,
                    "初始化插件上下文",
                    PluginRuntimeErrorCode.PLUGIN_CONTEXT_INITIALIZATION_FAILED,
                    () -> a.main.initializeContext(a.context));
            executeLifecycle(
                    meta,
                    PluginLogType.LOAD,
                    "执行插件onLoad生命周期",
                    PluginRuntimeErrorCode.PLUGIN_ON_LOAD_FAILED,
                    a.main::onLoad);
            a.enableAttempted = true;
            executeLifecycle(
                    meta,
                    PluginLogType.ENABLE,
                    "执行插件onEnable生命周期",
                    PluginRuntimeErrorCode.PLUGIN_ON_ENABLE_FAILED,
                    a.main::onEnable);
            return null;
        });
    }

    /**
     * 执行插件生命周期方法并记录对应阶段的异常类型。
     *
     * @param errorCode 生命周期错误码
     * @param operation 生命周期方法
     */
    private static void executeLifecycle(PluginRuntimeErrorCode errorCode, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException | LinkageError failure) {
            throw new PluginRuntimeException(errorCode, failure);
        }
    }

    /**
     * 执行插件生命周期方法并记录运行日志。
     *
     * @param meta 插件元数据
     * @param type 日志类型
     * @param operationName 生命周期操作名称
     * @param errorCode 生命周期错误码
     * @param operation 生命周期方法
     */
    private void executeLifecycle(PluginMeta meta, PluginLogType type, String operationName, PluginRuntimeErrorCode errorCode, Runnable operation) {
        long startTime = System.nanoTime();
        try {
            operation.run();
        } catch (RuntimeException | LinkageError failure) {
            PluginRuntimeException exception = new PluginRuntimeException(errorCode, failure);
            runtimeLogger.failure(meta, type, operationName + "失败", startTime, exception);
            throw exception;
        }
        runtimeLogger.success(meta, type, operationName + "成功", startTime);
    }

    private static void open(PluginInstance instance) {
        instance.state = PluginState.ENABLED;
        instance.error = null;
        instance.activation.gate.open();
    }

    private void stop(PluginInstance instance) throws Exception {
        executeLogged(
                instance.manifest.pluginMeta(),
                PluginLogType.UNLOAD,
                "停止插件运行环境",
                () -> {
                    stopInternal(instance);
                    return null;
                });
    }

    private void stopInternal(PluginInstance instance) throws Exception {
        var a = instance.activation;
        if (a == null) {
            return;
        }
        boolean wasOpen = a.gate.isOpen();
        try {
            a.gate.pauseAndDrain(drainTimeout);
            coordinator.remove(a.token);
        } catch (Exception | LinkageError e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            if (wasOpen && !installer.isBroken()) {
                a.gate.open();
            }
            if (installer.isBroken()) {
                instance.state = PluginState.FAILED;
            }
            instance.error = describe(e);
            throw e;
        }
        Throwable failure = cleanupActivation(a);
        instance.activation = null;
        activationOrder.remove(instance.id());
        instance.state = failure == null ? PluginState.DISABLED : PluginState.FAILED;
        if (failure == null) {
            instance.error = null;
            return;
        }
        PluginRuntimeException exception = new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CLEANUP_FAILED, "插件已停止，但生命周期清理失败: " + instance.id(), failure);
        instance.error = describe(exception);
        throw exception;
    }


    private static Throwable cleanupActivation(PluginInstance.Activation a) {
        Throwable failure = null;
        if (a.main != null && a.enableAttempted) {
            try {
                PluginLoader.withLoader(a.prepared.classLoader(), () -> {
                    executeLifecycle(PluginRuntimeErrorCode.PLUGIN_ON_DISABLE_FAILED, a.main::onDisable);
                    return null;
                });
            } catch (Exception | LinkageError e) {
                failure = e;
            }
        }
        if (a.main != null && a.loadAttempted) {
            try {
                PluginLoader.withLoader(a.prepared.classLoader(), () -> {
                    executeLifecycle(PluginRuntimeErrorCode.PLUGIN_ON_UNLOAD_FAILED, a.main::onUnload);
                    return null;
                });
            } catch (Exception | LinkageError e) {
                failure = append(failure, e);
            }
        }
        try {
            a.context.close();
        } catch (RuntimeException e) {
            failure = append(failure, e);
        }
        try {
            a.prepared.close();
        } catch (IOException e) {
            failure = append(failure, e);
        }
        return failure;
    }


    private void cleanupStartup(Throwable failure) {
        for (String id : List.copyOf(activationOrder).reversed()) {
            try {
                stop(requirePlugin(id));
            } catch (Exception | LinkageError cleanup) {
                failure.addSuppressed(cleanup);
                // 如果依赖者仍在运行，不能再强行卸载其依赖。
                if (requirePlugin(id).activation != null) {
                    break;
                }
            }
        }
    }

    private List<PluginInstance> startupOrder() {
        List<PluginInstance> result = new ArrayList<>();
        Set<String> active = new HashSet<>(), visited = new HashSet<>();
        for (String id : desiredEnabled.stream().sorted().toList()) {
            visit(id, active, visited, result);
        }
        return result;
    }


    private void visit(String id, Set<String> active, Set<String> visited, List<PluginInstance> result) {
        if (visited.contains(id)) {
            return;
        }
        if (!active.add(id)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_CYCLE, "插件依赖循环: " + id);
        }
        PluginInstance instance = requirePlugin(id);
        checkApi(instance.manifest);
        for (String dependency : instance.manifest.dependencies().keySet().stream().sorted().toList()) {
            checkDependency(instance, dependency);
            if (!desiredEnabled.contains(dependency)) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_NOT_ENABLED, id + " 依赖未启用的 " + dependency);
            }
            visit(dependency, active, visited, result);
        }
        active.remove(id);
        visited.add(id);
        result.add(instance);
    }

    private void requireEnabledDependencies(PluginInstance instance) {
        for (String id : instance.manifest.dependencies().keySet()) {
            PluginInstance dependency = checkDependency(instance, id);
            if (dependency.state != PluginState.ENABLED) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_NOT_ENABLED, "请先启用依赖插件: " + id);
            }
        }
    }

    private PluginInstance checkDependency(PluginInstance owner, String id) {
        PluginInstance dependency = plugins.get(PluginManifest.validateId(id));
        if (dependency == null) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_NOT_FOUND, "插件 " + owner.id() + " 缺少依赖: " + id);
        }
        String required = owner.manifest.dependencies().get(id);
        String actual = dependency.manifest.pluginMeta().version();
        if (!required.equals("*") && !required.equals(actual)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_VERSION_INCOMPATIBLE, "依赖插件: " + id + "，要求版本: " + required + "，实际版本: " + actual);
        }
        return dependency;
    }

    private void checkApi(PluginManifest manifest) {
        PluginMeta meta = manifest.pluginMeta();
        if (!apiVersion.equals(meta.apiVersion())) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.API_VERSION_INCOMPATIBLE, "插件: " + meta.id() + "，插件API版本: " + meta.apiVersion() + "，宿主API版本: " + apiVersion);
        }
    }


    private void saveDesired(Set<String> next) {
        Path temp = null;
        try {
            temp = Files.createTempFile(root, ".enabled-", ".tmp");
            Files.write(temp, next.stream().sorted().toList(), StandardCharsets.UTF_8);
            // 不支持原子替换时明确失败，避免写坏启用清单。
            Files.move(temp, root.resolve(PluginStorageConstants.ENABLED_FILE), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            desiredEnabled.clear();
            desiredEnabled.addAll(next);
        } catch (IOException e) {
            PluginRuntimeException failure = new PluginRuntimeException(PluginRuntimeErrorCode.ENABLED_FILE_WRITE_FAILED, e);
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException cleanup) {
                    failure.addSuppressed(cleanup);
                }
            }
            throw failure;
        }
    }


    private PluginInstance requirePlugin(String id) {
        PluginInstance result = plugins.get(PluginManifest.validateId(id));
        if (result == null) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_NOT_INSTALLED, "插件未安装: " + id);
        }
        return result;
    }

    private void requireInitialized() {
        if (!initialized) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.RUNTIME_NOT_INITIALIZED);
        }
    }

    private void requireScanned() {
        requireInitialized();
        if (!scanned) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.RUNTIME_NOT_SCANNED);
        }
    }

    private void requireOperational() {
        requireScanned();
        if (startupPending || !startupHandled) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.STARTUP_NOT_COMPLETED);
        }
        if (installer.isBroken()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.WEAVER_BROKEN);
        }
    }


    private <T> T manage(Operation<T> operation) {
        if (CallbackGate.inCallback() || managementLock.isHeldByCurrentThread()) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.REENTRANT_MANAGEMENT);
        }
        managementLock.lock();
        try {
            if (closed) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.RUNTIME_CLOSED);
            }
            if (installer.isBroken()) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.WEAVER_BROKEN);
            }
            return operation.run();
        } catch (RuntimeException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PluginRuntimeException(PluginRuntimeErrorCode.OPERATION_INTERRUPTED, e);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_STORAGE_FAILED, e);
        } catch (LinkageError | Exception e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_OPERATION_FAILED, e);
        } finally {
            managementLock.unlock();
        }
    }
    /**
     * 包装插件操作异常，保留已有的结构化异常类型。
     *
     * @param errorCode 默认操作错误码
     * @param failure 原始异常
     * @return 包装后的异常
     */
    private static RuntimeException wrapOperationFailure(PluginRuntimeErrorCode errorCode, Throwable failure) {
        if (failure instanceof PluginRuntimeException exception) {
            return exception;
        }
        if (failure instanceof QypPackageException exception) {
            return exception;
        }
        if (failure instanceof WeaverException exception) {
            return exception;
        }
        if (failure instanceof InterruptedException) {
            Thread.currentThread().interrupt();
            return new PluginRuntimeException(PluginRuntimeErrorCode.OPERATION_INTERRUPTED, failure);
        }
        return new PluginRuntimeException(errorCode, failure);
    }

    private static Throwable append(Throwable first, Throwable next) {
        if (first == null) {
            return next;
        }
        first.addSuppressed(next);
        return first;
    }

    /**
     * 获取适合持久化及对外展示的插件异常信息。
     *
     * @param e 原始异常
     * @return 安全的异常描述
     */
    private static String describe(Throwable e) {
        if (e instanceof PluginRuntimeException exception) {
            return exception.getErrorCode().getMessage();
        }
        if (e instanceof WeaverException exception) {
            return exception.getErrorCode().getMessage();
        }
        if (e instanceof QypPackageException exception) {
            return exception.getCode().getMessage();
        }
        if (e instanceof InterruptedException) {
            return PluginRuntimeErrorCode.OPERATION_INTERRUPTED.getMessage();
        }
        return "插件运行异常";
    }

    private static PluginInfo info(PluginInstance i) {
        return new PluginInfo(i.manifest.pluginMeta(), i.state, i.error, i.jar);
    }

    /**
     * 导入指定插件的独立解密密钥。
     *
     * @param pluginId 插件ID
     * @param keyId 解密密钥ID
     * @param cryptoVersion 加密协议版本
     * @param encoded Base64编码的解密密钥
     */
    public void registerEncryptionKey(String pluginId, String keyId, int cryptoVersion, String encoded) {
        manage(() -> {
            requireInitialized();
            var key = keyCodec.decodeEncryptionKey(encoded, cryptoVersion);
            try {
                keyStorage.register(pluginId, keyId, key);
            } catch (IOException e) {
                throw new PluginRuntimeException(
                        PluginRuntimeErrorCode.ENCRYPTION_KEY_STORE_FAILED, e);
            }
            return null;
        });
    }

    /**
     * 导入指定插件的可信签名公钥。
     *
     * @param pluginId 插件ID
     * @param keyId 签名密钥ID
     * @param cryptoVersion 签名协议版本
     * @param encoded Base64编码的签名公钥
     */
    public void registerTrustedKey(String pluginId, String keyId, int cryptoVersion, String encoded) {
        manage(() -> {
            requireInitialized();
            var publicKey = keyCodec.decodePublicKey(encoded, cryptoVersion);
            try {
                trustStorage.register(pluginId, keyId, cryptoVersion, publicKey);
            } catch (IOException e) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.TRUSTED_KEY_STORE_FAILED, e);
            }
            return null;
        });
    }

    private <T> T executeLogged(PluginMeta meta, PluginLogType type, String operationName, Operation<T> operation) throws Exception {
        long startTime = System.nanoTime();
        try {
            T result = operation.run();
            runtimeLogger.success(meta, type, operationName + "成功", startTime);
            return result;
        } catch (Exception | LinkageError e) {
            runtimeLogger.failure(meta, type, operationName + "失败", startTime, e);
            throw e;
        }
    }

    private <T> T manageLogged(String pluginId, PluginLogType type, String operationName, Operation<T> operation) {
        return manage(() -> {
            PluginInstance instance = pluginId == null ? null : plugins.get(pluginId);
            PluginMeta meta = instance == null ? null : instance.manifest.pluginMeta();
            return executeLogged(meta, type, operationName, operation);
        });
    }


    /**
     * 获取插件配置快照。
     *
     * @param pluginId 插件ID
     * @return 插件配置快照
     */
    public PluginConfigSnapshot getConfig(String pluginId) {
        return manage(() -> {
            requireOperational();
            PluginInstance instance = requirePlugin(pluginId);
            PluginConfigSnapshot snapshot = configManager.read(resolveDataDirectory(pluginId), instance.manifest.defaultConfig());
            if (instance.activation == null) {
                return snapshot;
            }
            return new PluginConfigSnapshot(
                    snapshot.defaultConfig(),
                    snapshot.customConfig(),
                    instance.activation.context.getConfig().getValues());
        });
    }


    /**
     * 局部更新插件配置。
     *
     * @param pluginId 插件ID
     * @param changes 待更新配置
     * @return 更新后的配置快照
     */
    public PluginConfigSnapshot updateConfig(String pluginId, Map<String, Object> changes) {
        return executeConfigOperation(pluginId, "更新插件配置", PluginConfigChangedEvent.ChangeType.UPDATE, (directory, defaults) -> configManager.update(directory, defaults, changes));
    }

    /**
     * 整体替换插件用户配置。
     *
     * @param pluginId 插件ID
     * @param custom 用户配置
     * @return 替换后的配置快照
     */
    public PluginConfigSnapshot replaceConfig(String pluginId, Map<String, Object> custom) {
        return executeConfigOperation(pluginId, "替换插件配置", PluginConfigChangedEvent.ChangeType.REPLACE, (directory, defaults) -> configManager.replace(directory, defaults, custom));
    }


    /**
     * 恢复插件默认配置。
     *
     * @param pluginId 插件ID
     * @return 重置后的配置快照
     */
    public PluginConfigSnapshot resetConfig(String pluginId) {
        return executeConfigOperation(pluginId, "重置插件配置", PluginConfigChangedEvent.ChangeType.RESET, configManager::reset);
    }


    /**
     * 重新读取磁盘上的插件配置。
     *
     * @param pluginId 插件ID
     * @return 重新加载后的配置快照
     */
    public PluginConfigSnapshot reloadConfig(String pluginId) {
        return executeConfigOperation(pluginId, "重新加载插件配置", PluginConfigChangedEvent.ChangeType.RELOAD, configManager::read);
    }

    private PluginConfigSnapshot executeConfigOperation(String pluginId, String operationName, PluginConfigChangedEvent.ChangeType changeType, ConfigOperation operation) {
        return manageLogged(pluginId, PluginLogType.CONFIG_UPDATE, operationName, () -> {
                    requireOperational();
                    PluginInstance instance = requirePlugin(pluginId);
                    Path directory = resolveDataDirectory(instance.id());
                    PluginConfigSnapshot snapshot = operation.execute(directory, instance.manifest.defaultConfig());
                    applyConfig(instance, snapshot, changeType);
                    return snapshot;
                });
    }

    private void applyConfig(PluginInstance instance, PluginConfigSnapshot snapshot, PluginConfigChangedEvent.ChangeType changeType) {
        var activation = instance.activation;
        if (activation == null) {
            return;
        }
        DefaultPluginConfig config = (DefaultPluginConfig) activation.context.getConfig();
        boolean changed = configManager.apply(config, snapshot);
        if (!changed || instance.state != PluginState.ENABLED) {
            return;
        }
        events.publishTo(activation.token, new PluginConfigChangedEvent(instance.id(), changeType, OffsetDateTime.now()));
    }


    /**
     * 解析当前插件直接依赖的API导出关系.
     * @param instance 当前插件实例
     * @return API导入管理器
     */
    private PluginApiImports resolveApiImports(PluginInstance instance) {
        List<PluginApiExport> imports = new ArrayList<>();
        for (String id : instance.manifest.dependencies().keySet().stream().sorted().toList()) {
            PluginInstance dependency = checkDependency(instance, id);
            if (dependency.activation == null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_NOT_ENABLED, "依赖插件尚未准备: " + id);
            }
            var classLoader = dependency.activation.prepared.classLoader();
            if (classLoader.isClosed()) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.DEPENDENCY_NOT_ENABLED, "依赖插件类加载器已关闭: " + id);
            }
            imports.add(new PluginApiExport(id, classLoader, dependency.manifest.exports()));
        }
        return new PluginApiImports(imports);
    }

}
