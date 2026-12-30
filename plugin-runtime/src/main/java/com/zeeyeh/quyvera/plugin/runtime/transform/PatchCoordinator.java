package com.zeeyeh.quyvera.plugin.runtime.transform;

import com.zeeyeh.quyvera.plugin.runtime.bridge.PatchBridge;
import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginContext;
import com.zeeyeh.quyvera.plugin.sdk.transform.PatchDefinition;
import com.zeeyeh.quyvera.plugin.weaver.instrumentation.TransformerInstaller;
import com.zeeyeh.quyvera.plugin.weaver.registry.RegisteredPatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Runtime的唯一转换协调入口：Bridge注册、完整候选规则、失败清理.
 * @author Qinloren
 * @date 2026/12/30 13:14
 */
public final class PatchCoordinator {
    private final TransformerInstaller installer;
    public PatchCoordinator(TransformerInstaller installer) {
        this.installer = installer;
    }

    public void add(String token, PluginContext context, CallbackGate gate, List<PatchDefinition> patches) {
        PatchBridge.registerActivation(token, context, gate, installer.getHostClassLoader(), patches);
        try {
            List<RegisteredPatch> candidate = new ArrayList<>(installer.getRegistry().snapshot().all());
            for (var p : patches) {
                candidate.add(new RegisteredPatch(context.getPluginId(), token, p));
            }
            installer.replacePatches(candidate);
        } catch (RuntimeException | LinkageError e) {
            PatchBridge.unregisterActivation(token);
            throw e;
        }
    }

    /**
     * 调用者必须已经停止接收新回调并等待在途回调退出.
     * @param token 激活令牌
     */
    public void remove(String token) {
        List<RegisteredPatch> candidate = installer.getRegistry().snapshot().all().stream()
            .filter(p -> !p.activationId().equals(token)).toList();
        installer.replacePatches(candidate);
        PatchBridge.unregisterActivation(token);
    }
}
