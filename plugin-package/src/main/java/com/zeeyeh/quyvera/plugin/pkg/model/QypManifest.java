package com.zeeyeh.quyvera.plugin.pkg.model;

import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import java.util.Map;

/**
 * QYP插件分发包描述信息。
 * @param formatVersion 分发包协议版本
 * @param plugin 插件元信息
 * @param payload 插件本体
 * @param signature 插件数字签名
 * @param resources 附加资源文件及SHA-256摘要
 * @author Qinloren
 * @date 2026/12/30 14:57
 */
public record QypManifest (int formatVersion, PluginMeta plugin, QypPayload payload, QypSignature signature, Map<String, String> resources) {

    public QypManifest {
        resources = resources == null ? Map.of() : Map.copyOf(resources);
    }
}
