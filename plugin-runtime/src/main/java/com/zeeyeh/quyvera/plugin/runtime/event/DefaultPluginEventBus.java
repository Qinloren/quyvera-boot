package com.zeeyeh.quyvera.plugin.runtime.event;

import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEventListener;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEventPublisher;
import com.zeeyeh.quyvera.plugin.sdk.event.PluginEventSubscription;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 同步事件总线；每个订阅归属一个激活ID.
 * @author Qinloren
 * @date 2026/12/30 13:11
 */
public final class DefaultPluginEventBus implements PluginEventPublisher {
    private record Subscription<E extends PluginEvent>(String owner, CallbackGate gate, Class<E> type,
        PluginEventListener<? super E> listener) {
        void fire(PluginEvent event) {
            listener.on(type.cast(event));
        }
    }

    private final List<Subscription<?>> subscriptions = new CopyOnWriteArrayList<>();
    private final System.Logger logger = System.getLogger(getClass().getName());
    public <E extends PluginEvent> PluginEventSubscription subscribe(String owner, CallbackGate gate, Class<E> type,
        PluginEventListener<? super E> listener) {
        var entry = new Subscription<>(owner, gate, Objects.requireNonNull(type), Objects.requireNonNull(listener));
        subscriptions.add(entry);
        return () -> subscriptions.remove(entry);
    }

    public void removeOwner(String owner) {
        subscriptions.removeIf(s -> s.owner().equals(owner));
    }

    @Override
    public void publish(PluginEvent event) {
        dispatch(null, event);
    }

    /**
     * 向指定插件激活实例发布事件。
     *
     * @param owner 插件激活ID
     * @param event 插件事件
     */
    public void publishTo(String owner, PluginEvent event) {
        Objects.requireNonNull(owner, "插件激活ID不能为空");
        dispatch(owner, event);
    }

    /**
     * 分发插件事件。
     * @param owner 目标激活ID，null表示广播
     * @param event 插件事件
     */
    private void dispatch(String owner, PluginEvent event) {
        Objects.requireNonNull(event);
        for (Subscription<?> entry : subscriptions) {
            if (owner != null && !owner.equals(entry.owner())) {
                continue;
            }
            if (!entry.type().isInstance(event)) {
                continue;
            }
            var lease = entry.gate().enter();
            if (lease == null) {
                continue;
            }
            try (lease) {
                entry.fire(event);
            } catch (RuntimeException | LinkageError e) {
                logger.log(System.Logger.Level.ERROR, "插件事件回调失败: " + entry.owner(), e);
            }
        }
    }
}
