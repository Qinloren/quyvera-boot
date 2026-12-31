package com.zeeyeh.quyvera.plugin.gradle.extension;

import org.gradle.api.Action;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

import javax.inject.Inject;

/**
 * Quyvera插件开发配置。
 * @author Qinloren
 * @date 2026/12/30 16:13
 */
public abstract class QuyveraPluginExtension {

    private final EncryptionExtension encryption;
    private final SigningExtension signing;

    @Inject
    public QuyveraPluginExtension(ObjectFactory objects) {
        this.encryption = objects.newInstance(EncryptionExtension.class);
        this.signing = objects.newInstance(SigningExtension.class);
    }

    /**
     * 插件业务Id。
     */
    public abstract Property<String> getPluginId();

    /**
     * 插件名称。
     */
    public abstract Property<String> getPluginName();

    /**
     * 插件版本。
     */
    public abstract Property<String> getPluginVersion();

    /**
     * 插件API版本。
     */
    public abstract Property<String> getApiVersion();

    /**
     * 插件描述。
     */
    public abstract Property<String> getDescription();

    /**
     * 插件入口类。
     */
    public abstract Property<String> getMainClass();

    /**
     * 插件作者列表。
     */
    public abstract ListProperty<String> getAuthors();

    /**
     * 字节码转换提供者列表。
     */
    public abstract ListProperty<String> getPatchProviders();

    /**
     * 插件依赖及对应版本。
     */
    public abstract MapProperty<String, String> getDependencies();

    /**
     * 插件默认配置。
     */
    public abstract MapProperty<String, Object> getDefaultConfig();

    /**
     * 附加资源目录。
     */
    public abstract DirectoryProperty getResourcesDirectory();

    /**
     * 插件分发包输出目录。
     */
    public abstract DirectoryProperty getOutputDirectory();

    /**
     * SDK依赖坐标。
     */
    public abstract Property<String> getSdkDependency();

    /**
     * 插件对外导出的API包.
     *
     * @return 导出包列表
     */
    public abstract ListProperty<String> getExports();

    public EncryptionExtension getEncryption() {
        return encryption;
    }

    public SigningExtension getSigning() {
        return signing;
    }

    public void encryption(Action<? super EncryptionExtension> action) {
        action.execute(encryption);
    }

    public void signing(Action<? super SigningExtension> action) {
        action.execute(signing);
    }
}