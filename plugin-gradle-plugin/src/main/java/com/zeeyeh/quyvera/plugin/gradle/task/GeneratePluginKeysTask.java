package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.gradle.util.PluginGradleExceptionUtil;
import com.zeeyeh.quyvera.plugin.gradle.util.PluginKeyFileUtil;
import com.zeeyeh.quyvera.plugin.pkg.crypto.CryptoRegistry;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyGenerator;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.ArrayList;
import java.util.List;

/**
 * 插件独立密钥生成任务。
 * @author Qinloren
 * @date 2026/12/30 16:15
 */
@UntrackedTask(because = "密钥生成属于一次性敏感操作，不参与构建缓存")
public abstract class GeneratePluginKeysTask extends DefaultTask {

    @Input
    public abstract Property<Integer> getEncryptionVersion();

    @Input
    public abstract Property<Integer> getSignatureVersion();

    @Internal
    public abstract RegularFileProperty getEncryptionKeyFile();

    @Internal
    public abstract RegularFileProperty getSigningPrivateKeyFile();

    @Internal
    public abstract RegularFileProperty getSigningPublicKeyFile();


    @TaskAction
    public void generate() {
        Path encryptionFile = getEncryptionKeyFile().get().getAsFile().toPath();
        Path privateFile = getSigningPrivateKeyFile().get().getAsFile().toPath();
        Path publicFile = getSigningPublicKeyFile().get().getAsFile().toPath();
        validateTargets(List.of(encryptionFile, privateFile, publicFile));
        try {
            CryptoRegistry registry = CryptoRegistry.createDefault();
            PluginKeyGenerator generator = new PluginKeyGenerator(registry);
            PluginKeyCodec codec = new PluginKeyCodec(registry);
            SecretKey encryptionKey = generator.generateEncryptionKey(getEncryptionVersion().get());
            KeyPair signingKeyPair = generator.generateSigningKeyPair(getSignatureVersion().get());
            writeKeys(encryptionFile, privateFile, publicFile, encryptionKey, signingKeyPair, codec);
            getLogger().lifecycle("Quyvera插件密钥生成完成");
            getLogger().lifecycle("加密密钥文件：{}", encryptionFile);
            getLogger().lifecycle("签名私钥文件：{}", privateFile);
            getLogger().lifecycle("签名公钥文件：{}", publicFile);
            getLogger().warn("请妥善保管加密密钥和签名私钥，不要提交到公开仓库");
        } catch (QypPackageException e) {
            throw PluginGradleExceptionUtil.convert("插件密钥生成失败", e);
        }
    }


    private void validateTargets(List<Path> files) {
        List<Path> normalized = files.stream().map(path -> path.toAbsolutePath().normalize()).toList();
        if (normalized.stream().distinct().count() != normalized.size()) {
            throw new GradleException("密钥输出路径不能重复");
        }
        for (Path file : normalized) {
            if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
                throw new GradleException("密钥文件已经存在，禁止覆盖：" + file);
            }
        }
    }

    private void writeKeys(Path encryptionFile, Path privateFile, Path publicFile, SecretKey encryptionKey, KeyPair signingKeyPair, PluginKeyCodec codec) {
        List<Path> createdFiles = new ArrayList<>();
        try {
            PluginKeyFileUtil.writeKey(encryptionFile, encryptionKey, codec);
            createdFiles.add(encryptionFile);
            PluginKeyFileUtil.writeKey(privateFile, signingKeyPair.getPrivate(), codec);
            createdFiles.add(privateFile);
            PluginKeyFileUtil.writeKey(publicFile, signingKeyPair.getPublic(), codec);
            createdFiles.add(publicFile);
        } catch (RuntimeException e) {
            rollbackKeys(createdFiles, e);
            throw e;
        }
    }

    private void rollbackKeys(List<Path> files, Throwable failure) {
        for (Path file : files.reversed()) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException | RuntimeException e) {
                failure.addSuppressed(e);
            }
        }
    }
}