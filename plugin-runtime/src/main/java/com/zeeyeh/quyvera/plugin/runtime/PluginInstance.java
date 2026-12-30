package com.zeeyeh.quyvera.plugin.runtime;

import com.zeeyeh.quyvera.plugin.runtime.context.DefaultPluginContext;
import com.zeeyeh.quyvera.plugin.runtime.lifecycle.CallbackGate;
import com.zeeyeh.quyvera.plugin.runtime.loader.PluginLoader;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.sdk.api.QuyveraPlugin;
import com.zeeyeh.quyvera.plugin.sdk.lifecycle.PluginState;

import java.nio.file.Path;

/**
 * 安装记录与本次激活的运行对象分离；禁用后只保留安装记录.
 * @author Qinloren
 * @date 2026/12/30 13:14
 */
final class PluginInstance {
    final Path jar;
    final PluginManifest manifest;
    volatile PluginState state = PluginState.DISCOVERED;
    volatile String error;
    Activation activation;
    PluginInstance(Path jar, PluginManifest manifest) {
        this.jar = jar;
        this.manifest = manifest;
    }
    String id() {
        return manifest.pluginMeta().id();
    }

    static final class Activation {
        final String token;
        final PluginLoader.Prepared prepared;
        final CallbackGate gate;
        final DefaultPluginContext context;
        QuyveraPlugin main;
        boolean loadAttempted;
        boolean enableAttempted;
        Activation(String token, PluginLoader.Prepared prepared, CallbackGate gate, DefaultPluginContext context) {
            this.token = token;
            this.prepared = prepared;
            this.gate = gate;
            this.context = context;
        }
    }
}
