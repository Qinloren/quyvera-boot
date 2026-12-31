package com.zeeyeh.quyvera.plugin.runtime.context;

import com.zeeyeh.quyvera.plugin.runtime.event.DefaultPluginEventBus;
import com.zeeyeh.quyvera.plugin.runtime.extension.DefaultExtensionRegistry;
import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.runtime.loader.MemoryPluginClassLoader;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginContext;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfig;
import com.zeeyeh.quyvera.plugin.sdk.event.*;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionPoint;
import com.zeeyeh.quyvera.plugin.sdk.extension.ExtensionRegistry;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogger;

import java.util.List;
import java.util.Objects;

/**
 * 每次激活独立上下文，卸载时使旧注册能力失效.
 * @author Qinloren
 * @date 2026/12/30 13:10
 */
public final class DefaultPluginContext implements PluginContext, AutoCloseable {
    private final String activationId;
    private final PluginMeta pluginMeta;
    private final PluginLogger logger;
    private final PluginConfig config;
    private final CallbackGate gate;
    private final DefaultPluginEventBus events;
    private final DefaultExtensionRegistry extensions;
    private boolean closed;
    private final MemoryPluginClassLoader classLoader;


    public DefaultPluginContext(String activationId, PluginMeta pluginMeta, PluginLogger logger, PluginConfig config, CallbackGate gate, DefaultPluginEventBus events, DefaultExtensionRegistry extensions, MemoryPluginClassLoader classLoader) {
        this.activationId = activationId;
        this.pluginMeta = pluginMeta;
        this.logger = logger;
        this.config = config;
        this.gate = gate;
        this.events = events;
        this.extensions = extensions;
        this.classLoader = Objects.requireNonNull(classLoader);
    }

    @Override
    public PluginMeta getPluginMeta() {
        return pluginMeta;
    }

    @Override
    public PluginLogger getLogger() {
        return logger;
    }

    @Override
    public PluginConfig getConfig() {
        return config;
    }

    @Override
    public PluginEventPublisher getEventPublisher() {
        return event -> {
            synchronized (this) {
                requireOpen();
            }
            events.publish(event);
        };
    }

    @Override
    public PluginEventSubscriber getEventSubscriber() {
        return new PluginEventSubscriber() {
            @Override
            public <E extends PluginEvent> PluginEventSubscription subscriber(Class<E> type,
                PluginEventListener<? super E> listener) {
                synchronized (DefaultPluginContext.this) {
                    requireOpen();
                    return events.subscribe(activationId, gate, type, listener);
                }
            }
        };
    }


    @Override
    public ExtensionRegistry getExtensionRegistry() {
        return new ExtensionRegistry() {
            @Override
            public <T extends ExtensionPoint> void register(Class<T> type, T extension) {
                synchronized (DefaultPluginContext.this) {
                    requireOpen();
                    extensions.register(activationId, gate, classLoader, type, extension);
                }
            }

            @Override
            public <T extends ExtensionPoint> T getExtension(Class<T> type) {
                return getExtensions(type)
                        .stream()
                        .findFirst()
                        .orElse(null);
            }

            @Override
            public <T extends ExtensionPoint> List<T> getExtensions(Class<T> type) {
                synchronized (DefaultPluginContext.this) {
                    requireOpen();
                    extensions.validateApiType(classLoader, type);
                    return extensions.getExtensions(type);
                }
            }
        };
    }


    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("插件上下文已关闭");
        }
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        events.removeOwner(activationId);
        extensions.removeOwner(activationId);
    }
}
