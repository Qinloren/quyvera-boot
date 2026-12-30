package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.gradle.validation.PluginJarValidator;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;
import org.gradle.work.DisableCachingByDefault;

/**
 * 插件构建产物校验任务。
 * @author Qinloren
 * @date 2026/12/30 16:29
 */
@DisableCachingByDefault(because = "插件JAR校验任务不生成独立构建产物")
public abstract class ValidatePluginTask extends DefaultTask {

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getJarFile();

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getManifestFile();

    @Input
    public abstract Property<String> getMainClass();

    @Input
    public abstract ListProperty<String> getPatchProviders();

    @TaskAction
    public void validate() {
        PluginJarValidator.validate(getJarFile().get().getAsFile().toPath(), getManifestFile().get().getAsFile().toPath(), getMainClass().get(), getPatchProviders().get());
        getLogger().lifecycle("Quyvera插件JAR校验通过");
    }
}