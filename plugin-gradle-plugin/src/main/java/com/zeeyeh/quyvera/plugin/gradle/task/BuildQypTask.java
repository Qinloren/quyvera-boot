package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.gradle.util.PluginGradleExceptionUtil;
import com.zeeyeh.quyvera.plugin.gradle.util.PluginKeyFileUtil;
import com.zeeyeh.quyvera.plugin.gradle.util.PluginMetadataUtil;
import com.zeeyeh.quyvera.plugin.gradle.util.PluginResourceUtil;
import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.crypto.LocalPluginKeyProvider;
import com.zeeyeh.quyvera.plugin.pkg.crypto.LocalPluginTrustProvider;
import com.zeeyeh.quyvera.plugin.pkg.crypto.PluginKeyCodec;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypBuildRequest;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import com.zeeyeh.quyvera.plugin.pkg.model.QypPackageContent;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;

/**
 * QYP加密插件分发包构建任务。
 * @author Qinloren
 * @date 2026/12/30 16:30
 */
@UntrackedTask(because = "加密构建涉及敏感密钥及随机数据，不参与构建缓存")
public abstract class BuildQypTask extends DefaultTask {

    @Input
    public abstract Property<String> getPluginId();

    @Input
    public abstract Property<String> getPluginName();

    @Input
    public abstract Property<String> getPluginVersion();

    @Input
    public abstract Property<String> getApiVersion();

    @Input
    public abstract Property<String> getPluginDescription();

    @Input
    public abstract Property<String> getMainClass();

    @Input
    public abstract ListProperty<String> getAuthors();

    @Input
    public abstract Property<Integer> getEncryptionVersion();

    @Input
    public abstract Property<Integer> getSignatureVersion();

    @Input
    public abstract Property<String> getEncryptionKeyId();

    @Input
    public abstract Property<String> getSigningKeyId();

    @Internal
    public abstract RegularFileProperty getEncryptionKeyFile();

    @Internal
    public abstract RegularFileProperty getSigningPrivateKeyFile();

    @Internal
    public abstract RegularFileProperty getSigningPublicKeyFile();

    @Internal
    public abstract RegularFileProperty getJarFile();

    @Internal
    public abstract RegularFileProperty getOutputFile();

    @Internal
    public abstract DirectoryProperty getResourcesDirectory();


    @TaskAction
    public void buildPackage() {
        LocalPluginKeyProvider keyProvider = new LocalPluginKeyProvider();
        LocalPluginTrustProvider trustProvider = new LocalPluginTrustProvider();
        try {
            PluginMeta meta = createMeta();
            QypPackageManager manager = QypPackageManager.createDefault(keyProvider, trustProvider);
            SecretKey encryptionKey = readEncryptionKey(manager.getKeyCodec());
            PrivateKey privateKey = readPrivateKey(manager.getKeyCodec());
            PublicKey publicKey = readPublicKey(manager.getKeyCodec());
            keyProvider.register(meta.id(), getEncryptionKeyId().get(), encryptionKey);
            trustProvider.register(meta.id(), getSigningKeyId().get(), publicKey);
            buildAndPublish(manager, meta, encryptionKey, privateKey);
        } catch (QypPackageException e) {
            throw PluginGradleExceptionUtil.convert("QYP分发包构建失败", e);
        } finally {
            keyProvider.clear();
            trustProvider.clear();
        }
    }


    private PluginMeta createMeta() {
        return PluginMetadataUtil.createMeta(getPluginId().get(), getPluginName().get(), getPluginVersion().get(), getPluginDescription().get(), getApiVersion().get(), getMainClass().get(), getAuthors().get());
    }

    private void buildAndPublish(QypPackageManager manager, PluginMeta meta, SecretKey encryptionKey, PrivateKey signingKey) {
        Path target = getOutputFile().get().getAsFile().toPath().toAbsolutePath().normalize();
        Path temporaryDirectory = null;
        Path temporaryFile = null;
        try {
            Files.createDirectories(target.getParent());
            temporaryDirectory = Files.createTempDirectory(target.getParent(), ".qyp-build-");
            temporaryFile = temporaryDirectory.resolve(target.getFileName());
            QypBuildRequest request = createRequest(meta, temporaryFile, encryptionKey, signingKey);
            QypManifest manifest = manager.build(request);
            verifyBuiltPackage(manager, temporaryFile);
            replaceOutput(temporaryFile, target);
            getLogger().lifecycle("Quyvera插件分发包构建成功：{} {}", manifest.plugin().id(), manifest.plugin().version());
            getLogger().lifecycle("输出文件：{}", target);
        } catch (IOException e) {
            throw new GradleException("生成QYP分发包失败", e);
        } finally {
            deleteTemporaryFile(temporaryFile);
            deleteTemporaryFile(temporaryDirectory);
        }
    }

    private QypBuildRequest createRequest(PluginMeta meta, Path output, SecretKey encryptionKey, PrivateKey signingKey) {
        Map<String, byte[]> resources = PluginResourceUtil.readResources(getResourcesDirectory().get().getAsFile().toPath());
        return new QypBuildRequest(meta, getJarFile().get().getAsFile().toPath(), output, getEncryptionVersion().get(), getSignatureVersion().get(), getEncryptionKeyId().get(), getSigningKeyId().get(), encryptionKey, signingKey, resources);
    }

    private SecretKey readEncryptionKey(PluginKeyCodec codec) {
        return PluginKeyFileUtil.readEncryptionKey(getEncryptionKeyFile().get().getAsFile().toPath(), getEncryptionVersion().get(), codec);
    }

    private PrivateKey readPrivateKey(PluginKeyCodec codec) {
        return PluginKeyFileUtil.readPrivateKey(getSigningPrivateKeyFile().get().getAsFile().toPath(), getSignatureVersion().get(), codec);
    }

    private PublicKey readPublicKey(PluginKeyCodec codec) {
        return PluginKeyFileUtil.readPublicKey(getSigningPublicKeyFile().get().getAsFile().toPath(), getSignatureVersion().get(), codec);
    }

    private void replaceOutput(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void deleteTemporaryFile(Path file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException | SecurityException e) {
            getLogger().warn("清理临时构建文件失败：{}", file, e);
        }
    }

    /**
     * 验证构建后的QYP分发包是否能够正常读取和解密。
     *
     * @param manager 分发包管理器
     * @param file 分发包路径
     */
    private void verifyBuiltPackage(QypPackageManager manager, Path file) {
        try (QypPackageContent content = manager.read(file)) {
            if (content.getManifest() == null) {
                throw new GradleException("QYP分发包缺少描述信息");
            }
        }
    }
}