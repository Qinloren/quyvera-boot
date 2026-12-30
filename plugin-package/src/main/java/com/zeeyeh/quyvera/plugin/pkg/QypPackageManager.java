package com.zeeyeh.quyvera.plugin.pkg;

import com.zeeyeh.quyvera.plugin.pkg.archive.QypPackageReader;
import com.zeeyeh.quyvera.plugin.pkg.archive.QypPackageWriter;
import com.zeeyeh.quyvera.plugin.pkg.crypto.*;
import com.zeeyeh.quyvera.plugin.pkg.model.QypBuildRequest;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import com.zeeyeh.quyvera.plugin.pkg.model.QypPackageContent;

import java.nio.file.Path;
import java.util.Objects;

/**
 * QYP插件分发包统一管理入口。
 * @author Qinloren
 * @date 2026/12/30 16:04
 */
public final class QypPackageManager {

    private final CryptoRegistry cryptoRegistry;
    private final PluginKeyGenerator keyGenerator;
    private final PluginKeyCodec keyCodec;
    private final QypPackageReader reader;
    private final QypPackageWriter writer;

    public QypPackageManager(CryptoRegistry cryptoRegistry, PluginKeyProvider keyProvider, PluginTrustProvider trustProvider) {
        this.cryptoRegistry = Objects.requireNonNull(cryptoRegistry);
        this.keyGenerator = new PluginKeyGenerator(cryptoRegistry);
        this.keyCodec = new PluginKeyCodec(cryptoRegistry);
        this.reader = new QypPackageReader(cryptoRegistry, keyProvider, trustProvider);
        this.writer = new QypPackageWriter(cryptoRegistry);
    }

    /**
     * 使用默认密码学策略创建管理器。
     */
    public static QypPackageManager createDefault(PluginKeyProvider keyProvider, PluginTrustProvider trustProvider) {
        return new QypPackageManager(CryptoRegistry.createDefault(), keyProvider, trustProvider);
    }

    /**
     * 构建加密插件分发包。
     */
    public QypManifest build(QypBuildRequest request) {
        return writer.write(request);
    }

    /**
     * 验证插件分发包签名和完整性。
     */
    public QypManifest verify(Path file) {
        return reader.verify(file);
    }

    /**
     * 验证并在内存中解密插件分发包。
     */
    public QypPackageContent read(Path file) {
        return reader.read(file);
    }

    public CryptoRegistry getCryptoRegistry() {
        return cryptoRegistry;
    }

    public PluginKeyGenerator getKeyGenerator() {
        return keyGenerator;
    }

    public PluginKeyCodec getKeyCodec() {
        return keyCodec;
    }
}