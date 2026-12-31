package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.gradle.util.PluginGradleExceptionUtil;
import com.zeeyeh.quyvera.plugin.gradle.util.PluginKeyFileUtil;
import com.zeeyeh.quyvera.plugin.pkg.QypPackageManager;
import com.zeeyeh.quyvera.plugin.pkg.crypto.LocalPluginKeyProvider;
import com.zeeyeh.quyvera.plugin.pkg.crypto.LocalPluginTrustProvider;
import com.zeeyeh.quyvera.plugin.pkg.exception.QypPackageException;
import com.zeeyeh.quyvera.plugin.pkg.model.QypManifest;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;
import org.gradle.work.DisableCachingByDefault;

import java.security.PublicKey;

/**
 * QYP插件分发包验证任务。
 * @author Qinloren
 * @date 2026/12/30 16:31
 */
@DisableCachingByDefault(because = "插件包验证任务不生成构建产物")
public abstract class VerifyQypTask extends DefaultTask {

    @Input
    public abstract Property<String> getPluginId();

    @Input
    public abstract Property<String> getPluginVersion();

    @Input
    public abstract Property<String> getSigningKeyId();

    @Input
    public abstract Property<Integer> getSignatureVersion();

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getSigningPublicKeyFile();

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getPackageFile();


    @TaskAction
    public void verify() {
        LocalPluginKeyProvider keyProvider = new LocalPluginKeyProvider();
        LocalPluginTrustProvider trustProvider = new LocalPluginTrustProvider();
        try {
            QypPackageManager manager = QypPackageManager.createDefault(keyProvider, trustProvider);
            PublicKey publicKey = PluginKeyFileUtil.readPublicKey(getSigningPublicKeyFile().get().getAsFile().toPath(), getSignatureVersion().get(), manager.getKeyCodec());
            trustProvider.register(getPluginId().get(), getSigningKeyId().get(), publicKey);
            QypManifest manifest = manager.verify(getPackageFile().get().getAsFile().toPath());
            validateMetadata(manifest);
            getLogger().lifecycle("Quyvera插件分发包验证通过：{} {}", manifest.plugin().id(), manifest.plugin().version());
        } catch (QypPackageException e) {
            throw PluginGradleExceptionUtil.convert("QYP分发包验证失败", e);
        } finally {
            keyProvider.clear();
            trustProvider.clear();
        }
    }


    private void validateMetadata(QypManifest manifest) {
        if (!getPluginId().get().equals(manifest.plugin().id())) {
            throw new GradleException("插件ID与当前项目配置不一致");
        }
        if (!getPluginVersion().get().equals(manifest.plugin().version())) {
            throw new GradleException("插件版本与当前项目配置不一致");
        }
        if (getSignatureVersion().get() != manifest.signature().cryptoVersion()) {
            throw new GradleException("签名协议版本与当前项目配置不一致");
        }
    }
}