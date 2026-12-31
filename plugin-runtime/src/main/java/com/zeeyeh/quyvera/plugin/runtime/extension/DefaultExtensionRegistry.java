package com.zeeyeh.quyvera.plugin.runtime.extension;

import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.runtime.loader.MemoryPluginClassLoader;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionPoint;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 返回宿主可见的代理，而非插件实现对象；禁用后旧代理拒绝新调用.
 * @author Qinloren
 * @date 2026/12/30 13:11
 */
public final class DefaultExtensionRegistry {
    private record Entry(String owner, CallbackGate gate, Class<?> type, Object target) {
    }

    private final Map<Long, Entry> entries = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final ClassLoader hostLoader;
    public DefaultExtensionRegistry(ClassLoader hostLoader) {
        this.hostLoader = hostLoader;
    }


    /**
     * 注册插件扩展实现.
     *
     * @param owner 插件激活ID
     * @param gate 回调门
     * @param ownerLoader 注册者类加载器
     * @param type 扩展接口
     * @param extension 扩展实现
     * @param <T> 扩展类型
     */
    public <T extends ExtensionPoint> void register(String owner, CallbackGate gate, MemoryPluginClassLoader ownerLoader, Class<T> type, T extension) {
        Objects.requireNonNull(owner);
        Objects.requireNonNull(gate);
        Objects.requireNonNull(ownerLoader);
        Objects.requireNonNull(type);
        Objects.requireNonNull(extension);
        if (!type.isInterface() || !Modifier.isPublic(type.getModifiers()) || !ExtensionPoint.class.isAssignableFrom(type) || !type.isInstance(extension)) {
            throw new IllegalArgumentException("扩展点必须为公共接口，且实现类型匹配");
        }
        validateApiType(ownerLoader, type);
        entries.put(sequence.incrementAndGet(), new Entry(owner, gate, type, extension));
    }


    public void removeOwner(String owner) {
        entries.entrySet().removeIf(e -> e.getValue().owner().equals(owner));
    }

    public <T extends ExtensionPoint> List<T> getExtensions(Class<T> type) {
        return entries.entrySet().stream().filter(e -> e.getValue().type() == type && e.getValue().gate().isOpen())
            .sorted(Map.Entry.comparingByKey()).map(e -> proxy(type, e.getKey())).toList();
    }

    private <T extends ExtensionPoint> T proxy(Class<T> type, Long key) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {
            type
        }, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> "QuyveraExtension[" + key + "]";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                };
            }
            Entry entry = entries.get(key);
            if (entry == null) {
                throw new IllegalStateException("插件扩展已注销");
            }
            var lease = entry.gate().enter();
            if (lease == null) {
                throw new IllegalStateException("插件扩展已停止接收调用");
            }
            try (lease) {
                return method.invoke(entry.target(), args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }));
    }


    /**
     * 校验插件是否有权使用指定扩展接口.
     * @param ownerLoader 当前插件类加载器
     * @param type 扩展接口
     */
    public void validateApiType(MemoryPluginClassLoader ownerLoader, Class<?> type) {
        Objects.requireNonNull(ownerLoader);
        Objects.requireNonNull(type);
        if (!type.isInterface() || !Modifier.isPublic(type.getModifiers()) || !ExtensionPoint.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("非法扩展接口类型");
        }
        if (isHostType(type)) {
            return;
        }
        if (ownerLoader.canAccessApiType(type)) {
            return;
        }
        throw new IllegalArgumentException("扩展接口未导出或未声明对应插件依赖: " + type.getName());
    }

    private boolean isHostType(Class<?> type) {
        try {
            return Class.forName(type.getName(), false, hostLoader) == type;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
