package com.zeeyeh.quyvera.plugin.runtime;

import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.util.DigestUtil;
import com.zeeyeh.quyvera.plugin.runtime.config.DefaultPluginConfig;
import com.zeeyeh.quyvera.plugin.runtime.constant.PluginStorageConstants;
import com.zeeyeh.quyvera.plugin.runtime.context.DefaultPluginContext;
import com.zeeyeh.quyvera.plugin.runtime.discovery.PluginScanner;
import com.zeeyeh.quyvera.plugin.runtime.event.DefaultPluginEventBus;
import com.zeeyeh.quyvera.plugin.runtime.extension.DefaultExtensionRegistry;
import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginLoader;
import com.zeeyeh.quyvera.plugin.runtime.logging.DefaultPluginLogger;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifestReader;
import com.zeeyeh.quyvera.plugin.runtime.storage.*;
import com.zeeyeh.quyvera.plugin.runtime.transform.PatchCoordinator;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEvent;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionPoint;
import com.zeeyeh.quyvera.plugin.sdk.lifecycle.PluginState;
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

    private static final AtomicReference<PluginRuntime> ACTIVE_RUNTIME = new AtomicReference<>();
    private Path root;
    private final String apiVersion;
    private final Duration drainTimeout;
    private final PluginManifestReader reader = new PluginManifestReader();
    private final ClassLoader hostLoader;
    private final char[] keystorePassword;
    private PluginScanner scanner;
    private PluginLoader loader;
    private PluginKeyCodec keyCodec;
    private PluginKeyStorage keyStorage;
    private PluginTrustStorage trustStorage;
    private PluginPackageStorage packageStorage;
    private PluginStorageRegistry storageRegistry;
    private final DefaultPluginEventBus events = new DefaultPluginEventBus();
    private final DefaultExtensionRegistry extensions;
    private final TransformerInstaller installer;
    private final PatchCoordinator coordinator;
    private final Map<String, PluginInstance> plugins = new ConcurrentHashMap<>();
    private final List<String> activationOrder = new ArrayList<>();
    private final LinkedHashSet<String> desiredEnabled = new LinkedHashSet<>();
    private final ReentrantLock managementLock = new ReentrantLock();
    private boolean initialized;
    private boolean scanned;
    private boolean startupPending;
    private boolean startupHandled;
    private boolean closed;

    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, char[] keystorePassword) {
        this(pluginsDirectory, hostAnchor, apiVersion, Duration.ofSeconds(15), keystorePassword);
    }

    public PluginRuntime(Path pluginsDirectory, Class<?> hostAnchor, String apiVersion, Duration drainTimeout, char[] keystorePassword) {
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
        this.coordinator = new PatchCoordinator(installer);
        this.keystorePassword = keystorePassword.clone();
    }


    public void initialize() {
        manage(() -> {
            if (initialized) {
                return null;
            }
            if (!ACTIVE_RUNTIME.compareAndSet(null, this)) {
                throw new IllegalStateException("当前JVM已经存在一个PluginRuntime");
            }
            try {
                root = StorageFileUtil.initializeDirectory(root);
                root = root.toRealPath();
                initializeStorage();
                installer.install();
                initialized = true;
                Arrays.fill(keystorePassword, '\0');
                return null;
            } catch (Exception | Error e) {
                closeStorage();
                ACTIVE_RUNTIME.compareAndSet(this, null);
                throw e;
            }
        });
    }


    /**
     * 初始化插件分发包及密钥持久化组件。
     */
    private void initializeStorage() throws IOException {
        CryptoRegistry cryptoRegistry = CryptoRegistry.createDefault();
        keyCodec = new PluginKeyCodec(cryptoRegistry);
        keyStorage = new PluginKeyStorage(root, keystorePassword);
        trustStorage = new PluginTrustStorage(root, keyCodec);
        QypPackageManager packageManager = new QypPackageManager(cryptoRegistry, keyStorage, trustStorage);
        packageStorage = new PluginPackageStorage(root, packageManager);
        storageRegistry = new PluginStorageRegistry(root);
        loader = new PluginLoader(hostLoader, packageManager);
        scanner = new PluginScanner(storageRegistry, packageStorage, loader);
    }

    /**
     * 释放插件持久化存储组件。
     */
    private void closeStorage() {
        if (keyStorage != null) {
            keyStorage.close();
        }
        scanner = null;
        loader = null;
        packageStorage = null;
        storageRegistry = null;
        trustStorage = null;
        keyStorage = null;
        keyCodec = null;
    }

    /**
     * 根据持久化记录发现已安装的QYP插件，暂不执行插件代码。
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
                    throw new IllegalStateException("插件ID重复: " + instance.id());
                }
            }
            Path enabled = root.resolve(PluginStorageConstants.ENABLED_FILE);
            Set<String> saved = new LinkedHashSet<>();
            if (Files.exists(enabled, LinkOption.NOFOLLOW_LINKS)) {
                if (!Files.isRegularFile(enabled, LinkOption.NOFOLLOW_LINKS)) {
                    throw new IOException("enabled.list不是普通文件");
                }
                for (String line : Files.readAllLines(enabled, StandardCharsets.UTF_8)) {
                    String id = line.trim();
                    if (id.isEmpty() || id.startsWith("#")) {
                        continue;
                    }
                    PluginManifest.validateId(id);
                    if (!discovered.containsKey(id)) {
                        throw new IllegalStateException("启用清单引用不存在的插件: " + id);
                    }
                    saved.add(id);
                }
            }
            plugins.putAll(discovered);
            desiredEnabled.addAll(saved);
            scanned = true;
            return listPlugins();
        });
    }

    /**
     * 启动第一阶段：依赖排序、加载Provider、编织字节码。Bridge暂不接受回调.
     * Spring初始化前调用；如果希望Spring启动期间Patch也生效，紧接着调用activatePrepared。
     */
    public void prepareStartup() {
        manage(() -> {
            requireScanned();
            if (startupHandled || startupPending || !activationOrder.isEmpty()) {
                throw new IllegalStateException("启动阶段只能执行一次");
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
     * 启动第二阶段：按依赖顺序执行onLoad/onEnable，成功后开放各自的回调.
     */
    public void activatePrepared() {
        manage(() -> {
            requireScanned();
            if (!startupPending) {
                throw new IllegalStateException("请先调用prepareStartup");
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
     * @param externalPackage 外部QYP文件路径
     * @return 插件安装信息
     */
    public PluginInfo install(Path externalPackage) {
        return manage(() -> {
            requireOperational();
            PluginStorageEntry entry = packageStorage.store(externalPackage);
            boolean committed = false;
            try {
                String id = entry.pluginId();
                if (plugins.containsKey(id) || storageRegistry.contains(id)) {
                    throw new IllegalStateException("插件已安装: " + id);
                }
                Path packagePath = packageStorage.resolve(entry);
                PluginManifest manifest = loader.readManifest(packagePath);
                validateStorageEntry(entry, manifest);
                checkApi(manifest);
                PluginInstance instance = new PluginInstance(packagePath, manifest);
                storageRegistry.register(entry);
                committed = true;
                plugins.put(id, instance);
                return info(instance);
            } catch (Exception | Error failure) {
                if (!committed) {
                    try {
                        packageStorage.delete(entry);
                    } catch (Exception cleanup) {
                        failure.addSuppressed(cleanup);
                    }
                }
                throw failure;
            }
        });
    }

    /**
     * 校验持久化安装记录与实际插件描述是否一致。
     */
    private static void validateStorageEntry(PluginStorageEntry entry, PluginManifest manifest) {
        PluginMeta meta = manifest.pluginMeta();
        if (!entry.pluginId().equals(meta.id())) {
            throw new IllegalArgumentException("插件存储记录与实际插件ID不一致");
        }
        if (!entry.version().equals(meta.version())) {
            throw new IllegalArgumentException("插件存储记录与实际插件版本不一致");
        }
    }

    /**
     * 启用插件.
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
                throw new IllegalStateException("存在未清理激活，请先禁用或重启: " + id);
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
                instance.state = PluginState.FAILED;
                instance.error = describe(failure);
                throw failure;
            }
            return null;
        });
    }

    /**
     * 禁用插件.
     * @param id 插件ID
     */
    public void disable(String id) {
        manage(() -> {
            requireOperational();
            PluginInstance instance = requirePlugin(id);
            disableInternal(instance);
            return null;
        });
    }


    private void disableInternal(PluginInstance instance) throws Exception {
        String id = instance.id();
        // 已启用或待启用的依赖者必须先停掉；避免下次启动出现不满足的依赖。
        for (PluginInstance other : plugins.values()) {
            if (!other.id().equals(id) && (other.activation != null || desiredEnabled.contains(other.id()))
                && other.manifest.dependencies().containsKey(id)) {
                throw new IllegalStateException("请先禁用依赖此插件的 " + other.id());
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
            // 激活仍在内存时，恢复启用清单；如果已经释放则维持禁用。
            if (instance.activation != null && !desiredEnabled.equals(old)) {
                try {
                    saveDesired(old);
                } catch (Exception e) {
                    failure.addSuppressed(e);
                }
            }
            throw failure;
        }
    }


    /**
     * 禁用并卸载插件。
     * 保留插件运行数据、配置文件及已导入的密钥。
     * @param id 插件ID
     */
    public void uninstall(String id) {
        manage(() -> {
            requireOperational();
            PluginInstance instance = requirePlugin(id);
            PluginStorageEntry entry = storageRegistry.find(id).orElseThrow(() -> new IllegalStateException("插件存储记录不存在: " + id));
            if (!packageStorage.resolve(entry).equals(instance.jar)) {
                throw new IllegalStateException("插件存储记录与运行时路径不一致: " + id);
            }
            disableInternal(instance);
            if (instance.activation != null) {
                throw new IllegalStateException("插件仍在内存中");
            }
            storageRegistry.remove(id);
            instance.state = PluginState.UNLOADED;
            plugins.remove(id, instance);
            try {
                packageStorage.delete(entry);
            } catch (IOException e) {
                throw new IOException("插件已从注册表卸载，但残留QYP文件清理失败: " + id, e);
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
            throw new IllegalStateException("禁止在插件回调或管理操作中关闭Runtime");
        }
        managementLock.lock();
        try {
            if (closed) {
                return;
            }
            for (String id : List.copyOf(activationOrder).reversed()) {
                try {
                    stop(requirePlugin(id));
                } catch (Exception | LinkageError e) {
                    throw new IllegalStateException("关闭插件失败: " + id + "，未强制释放仍可能使用的类加载器", e);
                }
            }
            if (installer.isInstalled() && !installer.uninstall()) {
                throw new IllegalStateException("Transformer注销失败");
            }
            closeStorage();
            Arrays.fill(keystorePassword, '\0');
            closed = true;
            ACTIVE_RUNTIME.compareAndSet(this, null);
        } finally {
            managementLock.unlock();
        }
    }


    @Override
    public void close() {
        shutdown();
    }

    private void prepare(PluginInstance instance) throws Exception {
        checkApi(instance.manifest);
        Path dataDirectory = resolveDataDirectory(instance.id());
        Map<String, Object> config = new LinkedHashMap<>(instance.manifest.defaultConfig());
        config.putAll(reader.readConfig(dataDirectory.resolve("config.yml")));
        PluginLoader.Prepared prepared = loader.prepare(instance.jar, instance.manifest);
        String token = UUID.randomUUID().toString();
        CallbackGate gate = new CallbackGate(prepared.classLoader());
        var context = new DefaultPluginContext(token, instance.manifest.pluginMeta(),
            new DefaultPluginLogger(instance.id()),
            new DefaultPluginConfig(config), gate, events, extensions);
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
     * @param pluginId 插件ID
     * @return 插件数据目录
     * @throws IOException 数据目录初始化失败
     */
    private Path resolveDataDirectory(String pluginId) throws IOException {
        PluginManifest.validateId(pluginId);
        Path dataRoot = StorageFileUtil.initializeDirectory(root.resolve(PluginStorageConstants.DATA_DIRECTORY));
        String directoryName = DigestUtil.sha256Hex(pluginId.getBytes(StandardCharsets.UTF_8));
        return StorageFileUtil.initializeDirectory(dataRoot.resolve(directoryName));
    }

    private void runLifecycle(PluginInstance instance) throws Exception {
        var a = Objects.requireNonNull(instance.activation);
        a.main = loader.instantiateMain(a.prepared, instance.manifest);
        PluginLoader.withLoader(a.prepared.classLoader(), () -> {
            a.loadAttempted = true;
            a.main.initializeContext(a.context);
            a.main.onLoad();
            a.enableAttempted = true;
            a.main.onEnable();
            return null;
        });
    }

    private static void open(PluginInstance instance) {
        instance.state = PluginState.ENABLED;
        instance.error = null;
        instance.activation.gate.open();
    }

    private void stop(PluginInstance instance) throws Exception {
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
        instance.error = failure == null ? null : describe(failure);
        if (failure != null) {
            throw new IllegalStateException("插件已停止，但清理回调报错: " + instance.id(), failure);
        }
    }

    private static Throwable cleanupActivation(PluginInstance.Activation a) {
        Throwable failure = null;
        if (a.main != null && a.enableAttempted) {
            try {
                PluginLoader.withLoader(a.prepared.classLoader(), () -> {
                    a.main.onDisable();
                    return null;
                });
            } catch (Exception | LinkageError e) {
                failure = e;
            }
        }
        if (a.main != null && a.loadAttempted) {
            try {
                PluginLoader.withLoader(a.prepared.classLoader(), () -> {
                    a.main.onUnload();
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
            throw new IllegalStateException("插件依赖循环: " + id);
        }
        PluginInstance instance = requirePlugin(id);
        checkApi(instance.manifest);
        for (String dependency : instance.manifest.dependencies().keySet().stream().sorted().toList()) {
            if (!desiredEnabled.contains(dependency)) {
                throw new IllegalStateException(id + " 依赖未启用的 " + dependency);
            }
            checkDependency(instance, dependency);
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
                throw new IllegalStateException("请先启用依赖插件: " + id);
            }
        }
    }

    private PluginInstance checkDependency(PluginInstance owner, String id) {
        PluginInstance dependency = requirePlugin(id);
        String required = owner.manifest.dependencies().get(id);
        if (!required.equals("*") && !required.equals(dependency.manifest.pluginMeta().version())) {
            throw new IllegalArgumentException("插件依赖版本不匹配: " + id + "，需要 " + required);
        }
        return dependency;
    }

    private void checkApi(PluginManifest manifest) {
        if (!apiVersion.equals(manifest.pluginMeta().apiVersion())) {
            throw new IllegalArgumentException("SDK API版本不兼容: " + manifest.pluginMeta().id() + "，宿主=" + apiVersion);
        }
    }

    private void saveDesired(Set<String> next) throws IOException {
        Path temp = Files.createTempFile(root, ".enabled-", ".tmp");
        try {
            Files.write(temp, next.stream().sorted().toList(), StandardCharsets.UTF_8);
            // 不支持原子替换时明确失败，避免写坏启用清单。
            Files.move(temp, root.resolve(PluginStorageConstants.ENABLED_FILE), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            desiredEnabled.clear();
            desiredEnabled.addAll(next);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private PluginInstance requirePlugin(String id) {
        PluginInstance result = plugins.get(PluginManifest.validateId(id));
        if (result == null) {
            throw new IllegalArgumentException("插件未安装: " + id);
        }
        return result;
    }

    private void requireInitialized() {
        if (!initialized) {
            throw new IllegalStateException("请先initialize");
        }
    }

    private void requireScanned() {
        requireInitialized();
        if (!scanned) {
            throw new IllegalStateException("请先loadAll");
        }
    }

    private void requireOperational() {
        requireScanned();
        if (startupPending || !startupHandled) {
            throw new IllegalStateException("请先完成startEnabled或prepareStartup/activatePrepared");
        }
        if (installer.isBroken()) {
            throw new IllegalStateException("Weaver已损坏，请重启宿主");
        }
    }

    private <T> T manage(Operation<T> operation) {
        if (CallbackGate.inCallback() || managementLock.isHeldByCurrentThread()) {
            throw new IllegalStateException("禁止在插件回调或生命周期中同步管理插件");
        }
        managementLock.lock();
        try {
            if (closed) {
                throw new IllegalStateException("Runtime已关闭");
            }
            if (installer.isBroken()) {
                throw new IllegalStateException("Weaver回滚失败，请重启宿主");
            }
            return operation.run();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception | LinkageError e) {
            throw new IllegalStateException("插件运行时操作失败: " + describe(e), e);
        } finally {
            managementLock.unlock();
        }
    }

    private static Throwable append(Throwable first, Throwable next) {
        if (first == null) {
            return next;
        }
        first.addSuppressed(next);
        return first;
    }

    private static String describe(Throwable e) {
        return e.getClass().getSimpleName() + ": " + e.getMessage();
    }

    private static PluginInfo info(PluginInstance i) {
        return new PluginInfo(i.manifest.pluginMeta(), i.state, i.error, i.jar);
    }

    /**
     * 导入指定插件的独立解密密钥。
     * @param pluginId 插件ID
     * @param keyId 解密密钥ID
     * @param cryptoVersion 加密协议版本
     * @param encoded Base64编码的解密密钥
     */
    public void registerEncryptionKey(String pluginId, String keyId, int cryptoVersion, String encoded) {
        manage(() -> {
            requireInitialized();
            var key = keyCodec.decodeEncryptionKey(encoded, cryptoVersion);
            keyStorage.register(pluginId, keyId, key);
            return null;
        });
    }

    /**
     * 导入指定插件的可信签名公钥。
     * @param pluginId 插件ID
     * @param keyId 签名密钥ID
     * @param cryptoVersion 签名协议版本
     * @param encoded Base64编码的签名公钥
     */
    public void registerTrustedKey(String pluginId, String keyId, int cryptoVersion, String encoded) {
        manage(() -> {
            requireInitialized();
            var publicKey = keyCodec.decodePublicKey(encoded, cryptoVersion);
            trustStorage.register(pluginId, keyId, cryptoVersion, publicKey);
            return null;
        });
    }
}
