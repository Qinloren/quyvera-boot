package com.zeeyeh.quyvera.plugin.gradle.task;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

/**
 * QYP插件分发包清理任务。
 * @author Qinloren
 * @date 2026/12/30 16:32
 */
@UntrackedTask(because = "清理任务需要直接检查文件系统状态")
public abstract class CleanQypTask extends DefaultTask {

    @Internal
    public abstract RegularFileProperty getPackageFile();

    @TaskAction
    public void cleanPackage() {
        Path file = getPackageFile().get().getAsFile().toPath().toAbsolutePath().normalize();
        validateTarget(file);
        try {
            if (Files.deleteIfExists(file)) {
                getLogger().lifecycle("已删除QYP分发包：{}", file);
            } else {
                getLogger().lifecycle("当前QYP分发包不存在，无需清理");
            }
        } catch (IOException e) {
            throw new GradleException("清理QYP分发包失败", e);
        }
    }

    private void validateTarget(Path file) {
        String name = file.getFileName().toString();
        if (!name.endsWith(QypConstants.FILE_EXTENSION)) {
            throw new GradleException("禁止清理非QYP文件：" + file);
        }
        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS) && !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new GradleException("QYP清理目标不是普通文件：" + file);
        }
    }
}