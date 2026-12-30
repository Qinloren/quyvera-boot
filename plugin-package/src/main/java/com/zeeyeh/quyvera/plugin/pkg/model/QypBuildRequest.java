package com.zeeyeh.quyvera.plugin.pkg.model;

import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import javax.crypto.SecretKey;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * QYP插件分发包构建参数。
 * @author Qinloren
 * @date 2026/12/30 15:55
 */
public record QypBuildRequest(
        PluginMeta plugin,
        Path jarFile,
        Path outputFile,
        int encryptionVersion,
        int signatureVersion,
        String encryptionKeyId,
        String signingKeyId,
        SecretKey encryptionKey,
        PrivateKey signingKey,
        Map<String, byte[]> resources
) {

    public QypBuildRequest {
        Objects.requireNonNull(plugin, "插件元数据不能为空");
        Objects.requireNonNull(jarFile, "插件JAR路径不能为空");
        Objects.requireNonNull(outputFile, "输出路径不能为空");
        Objects.requireNonNull(encryptionKey, "加密密钥不能为空");
        Objects.requireNonNull(signingKey, "签名私钥不能为空");
        resources = copyResources(resources);
    }

    @Override
    public Map<String, byte[]> resources() {
        return copyResources(resources);
    }

    /**
     * 避免日志输出密钥相关对象。
     */
    @Override
    public String toString() {
        return "QypBuildRequest[pluginId=" + plugin.id()
                + ", version=" + plugin.version()
                + ", outputFile=" + outputFile + "]";
    }

    private static Map<String, byte[]> copyResources(Map<String, byte[]> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        Map<String, byte[]> copy = new LinkedHashMap<>();
        source.forEach((name, data) -> copy.put(name, data.clone()));
        return Map.copyOf(copy);
    }
}