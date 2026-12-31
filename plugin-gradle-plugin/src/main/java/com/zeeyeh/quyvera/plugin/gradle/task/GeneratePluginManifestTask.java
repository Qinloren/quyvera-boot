package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.gradle.util.PluginMetadataUtil;
import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 运行时插件描述文件生成任务。
 * @author Qinloren
 * @date 2026/12/30 16:17
 */
@DisableCachingByDefault(because = "插件描述文件生成开销较小")
public abstract class GeneratePluginManifestTask extends DefaultTask {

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
    public abstract ListProperty<String> getPatchProviders();

    @Input
    public abstract MapProperty<String, String> getDependencies();

    @Input
    public abstract MapProperty<String, Object> getDefaultConfig();

    @Input
    public abstract ListProperty<String> getExports();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @TaskAction
    public void generate() {
        PluginMeta meta = createMeta();
        Map<String, Object> manifest = PluginMetadataUtil.createManifest(meta, getPatchProviders().get(), getDependencies().get(), getDefaultConfig().get(), getExports().get());
        Path directory = getOutputDirectory().get().getAsFile().toPath();
        Path output = directory.resolve(QypConstants.PLUGIN_MANIFEST_FILE);
        writeManifest(output, manifest);
        getLogger().lifecycle("Quyvera插件描述文件已生成：{}", output);
    }

    private PluginMeta createMeta() {
        return PluginMetadataUtil.createMeta(getPluginId().get(), getPluginName().get(), getPluginVersion().get(), getPluginDescription().get(), getApiVersion().get(), getMainClass().get(), getAuthors().get());
    }

    private void writeManifest(Path file, Map<String, Object> manifest) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);
        String content = yaml.dump(manifest);
        byte[] data = content.getBytes(StandardCharsets.UTF_8);
        if (data.length > QypConstants.MAX_MANIFEST_SIZE) {
            throw new GradleException("插件描述文件超过大小限制");
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, data);
        } catch (IOException e) {
            throw new GradleException("生成插件描述文件失败", e);
        }
    }
}