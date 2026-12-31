package com.zeeyeh.quyvera.plugin.runtime.registry;

import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchRegistrar;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 每次激活独立收集规则，收集结束后冻结.
 * @author Qinloren
 * @date 2026/12/30 13:14
 */
public final class DefaultPatchRegistrar implements PatchRegistrar {
    private final Map<String, PatchDefinition> definitions = new LinkedHashMap<>();
    private boolean frozen;
    @Override
    public synchronized void register(PatchDefinition definition) {
        Objects.requireNonNull(definition);
        if (frozen) {
            throw new IllegalStateException("Patch注册阶段已结束");
        }
        if (definitions.putIfAbsent(definition.id(), definition) != null) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.DUPLICATE_PATCH_ID, "重复Patch ID: " + definition.id());
        }
    }

    public synchronized List<PatchDefinition> freeze() {
        frozen = true;
        return List.copyOf(definitions.values());
    }
}
