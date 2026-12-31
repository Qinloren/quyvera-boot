package com.zeeyeh.quyvera.plugin.gradle;

import com.zeeyeh.quyvera.plugin.gradle.constant.GradlePluginConstants;
import com.zeeyeh.quyvera.plugin.gradle.extension.EncryptionExtension;
import com.zeeyeh.quyvera.plugin.gradle.extension.QuyveraPluginExtension;
import com.zeeyeh.quyvera.plugin.gradle.extension.SigningExtension;
import com.zeeyeh.quyvera.plugin.gradle.task.*;
import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;

import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.Directory;
import org.gradle.api.file.ProjectLayout;
import org.gradle.api.file.RegularFile;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.jvm.tasks.Jar;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Quyvera插件开发构建工具入口。
 * @author Qinloren
 * @date 2026/12/30 16:17
 */
public final class QuyveraGradlePlugin implements Plugin<Project> {

    private static final Pattern FILE_COMPONENT_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._+-]{0,127}");

    @Override
    public void apply(Project project) {
        project.getPluginManager().apply(JavaPlugin.class);
        QuyveraPluginExtension extension = project.getExtensions().create(GradlePluginConstants.EXTENSION_NAME, QuyveraPluginExtension.class);
        configureDefaults(project, extension);
        configureEncryption(project, extension);
        configureSigning(project, extension);
        configureSdkDependency(project, extension);
        registerGenerateKeysTask(project, extension);
        TaskProvider<GeneratePluginManifestTask> manifestTask = registerGenerateManifestTask(project, extension);
        configureGeneratedResources(project, manifestTask);
        TaskProvider<Jar> jarTask = project.getTasks().named(JavaPlugin.JAR_TASK_NAME, Jar.class);
        Provider<RegularFile> packageFile = resolvePackageFile(extension);
        TaskProvider<ValidatePluginTask> validateTask = registerValidateTask(project, extension, jarTask, manifestTask);
        registerBuildTask(project, extension, jarTask, validateTask, packageFile);
        registerVerifyTask(project, extension, packageFile);
        registerCleanTask(project, packageFile);
    }

    /**
     * 配置插件SDK编译依赖。
     */
    private void configureSdkDependency(Project project, QuyveraPluginExtension extension) {
        project.afterEvaluate(ignored -> {
            String dependency = extension.getSdkDependency().getOrNull();
            if (dependency == null || dependency.isBlank()) {
                return;
            }
            project.getDependencies().add(JavaPlugin.COMPILE_ONLY_CONFIGURATION_NAME, dependency);
        });
    }

    /**
     * 配置插件开发默认参数。
     */
    private void configureDefaults(Project project, QuyveraPluginExtension extension) {
        ProjectLayout layout = project.getLayout();
        extension.getPluginId().convention(project.getName());
        extension.getPluginName().convention(project.getName());
        extension.getPluginVersion().convention(project.provider(() -> project.getVersion().toString()));
        extension.getApiVersion().convention("1.0.0");
        extension.getDescription().convention("");
        extension.getAuthors().convention(List.of());
        extension.getPatchProviders().convention(List.of());
        extension.getDependencies().convention(Map.of());
        extension.getDefaultConfig().convention(Map.of());
        extension.getResourcesDirectory().convention(layout.getProjectDirectory().dir("src/main/qyp"));
        extension.getOutputDirectory().convention(layout.getBuildDirectory().dir(GradlePluginConstants.DISTRIBUTION_DIRECTORY));
        extension.getExports().convention(List.of());
    }

    /**
     * 配置默认加密参数。
     */
    private void configureEncryption(Project project, QuyveraPluginExtension extension) {
        EncryptionExtension encryption = extension.getEncryption();
        Directory keyDirectory = project.getLayout().getProjectDirectory().dir(GradlePluginConstants.DEFAULT_KEY_DIRECTORY);
        encryption.getCryptoVersion().convention(QypConstants.DEFAULT_ENCRYPTION_VERSION);
        encryption.getKeyId().convention(extension.getPluginId().zip(encryption.getCryptoVersion(), (id, version) -> id + "-encryption-v" + version));
        encryption.getKeyFile().convention(keyDirectory.file(GradlePluginConstants.ENCRYPTION_KEY_FILE));
    }

    /**
     * 配置默认签名参数。
     */
    private void configureSigning(Project project, QuyveraPluginExtension extension) {
        SigningExtension signing = extension.getSigning();
        Directory keyDirectory = project.getLayout().getProjectDirectory().dir(GradlePluginConstants.DEFAULT_KEY_DIRECTORY);
        signing.getCryptoVersion().convention(QypConstants.DEFAULT_SIGNATURE_VERSION);
        signing.getKeyId().convention(extension.getPluginId().zip(signing.getCryptoVersion(), (id, version) -> id + "-signing-v" + version));
        signing.getPrivateKeyFile().convention(keyDirectory.file(GradlePluginConstants.SIGNING_PRIVATE_KEY_FILE));
        signing.getPublicKeyFile().convention(keyDirectory.file(GradlePluginConstants.SIGNING_PUBLIC_KEY_FILE));
    }

    /**
     * 注册插件密钥生成任务。
     */
    private void registerGenerateKeysTask(Project project, QuyveraPluginExtension extension) {
        project.getTasks().register(
                GradlePluginConstants.GENERATE_KEYS_TASK,
                GeneratePluginKeysTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("生成Quyvera插件独立密钥");
                    task.getEncryptionVersion().set(extension.getEncryption().getCryptoVersion());
                    task.getSignatureVersion().set(extension.getSigning().getCryptoVersion());
                    task.getEncryptionKeyFile().set(extension.getEncryption().getKeyFile());
                    task.getSigningPrivateKeyFile().set(extension.getSigning().getPrivateKeyFile());
                    task.getSigningPublicKeyFile().set(extension.getSigning().getPublicKeyFile());
                }
        );
    }

    /**
     * 注册插件描述文件生成任务。
     */
    private TaskProvider<GeneratePluginManifestTask> registerGenerateManifestTask(Project project, QuyveraPluginExtension extension) {
        return project.getTasks().register(
                GradlePluginConstants.GENERATE_MANIFEST_TASK,
                GeneratePluginManifestTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("生成Quyvera运行时插件描述文件");
                    task.getPluginId().set(extension.getPluginId());
                    task.getPluginName().set(extension.getPluginName());
                    task.getPluginVersion().set(extension.getPluginVersion());
                    task.getApiVersion().set(extension.getApiVersion());
                    task.getPluginDescription().set(extension.getDescription());
                    task.getMainClass().set(extension.getMainClass());
                    task.getAuthors().set(extension.getAuthors());
                    task.getPatchProviders().set(extension.getPatchProviders());
                    task.getDependencies().set(extension.getDependencies());
                    task.getDefaultConfig().set(extension.getDefaultConfig());
                    task.getOutputDirectory().set(project.getLayout().getBuildDirectory().dir(GradlePluginConstants.GENERATED_RESOURCES_DIRECTORY));
                    task.getExports().set(extension.getExports());
                }
        );
    }

    /**
     * 将自动生成的描述文件加入Java资源目录。
     */
    private void configureGeneratedResources(Project project, TaskProvider<GeneratePluginManifestTask> manifestTask) {
        SourceSetContainer sourceSets = project.getExtensions().getByType(SourceSetContainer.class);
        sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME, sourceSet -> sourceSet.getResources().srcDir(manifestTask.flatMap(GeneratePluginManifestTask::getOutputDirectory)));
        project.getTasks().named(JavaPlugin.PROCESS_RESOURCES_TASK_NAME).configure(task -> task.dependsOn(manifestTask));
    }

    /**
     * 解析插件分发包输出文件。
     */
    private Provider<RegularFile> resolvePackageFile(QuyveraPluginExtension extension) {
        Provider<String> fileName = extension.getPluginId().zip(extension.getPluginVersion(), this::createPackageFileName);
        return extension.getOutputDirectory().file(fileName);
    }

    private String createPackageFileName(String pluginId, String version) {
        validateFileComponent(pluginId, "插件ID");
        validateFileComponent(version, "插件版本");
        return pluginId + "-" + version + QypConstants.FILE_EXTENSION;
    }

    private void validateFileComponent(String value, String field) {
        if (value == null || !FILE_COMPONENT_PATTERN.matcher(value).matches()) {
            throw new GradleException(field + "不能用于生成QYP文件名称");
        }
    }

    /**
     * 注册插件构建产物校验任务。
     */
    private TaskProvider<ValidatePluginTask> registerValidateTask(Project project, QuyveraPluginExtension extension, TaskProvider<Jar> jarTask, TaskProvider<GeneratePluginManifestTask> manifestTask) {
        return project.getTasks().register(
                GradlePluginConstants.VALIDATE_PLUGIN_TASK,
                ValidatePluginTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("校验Quyvera插件构建产物");
                    task.dependsOn(jarTask);
                    task.getJarFile().set(jarTask.flatMap(Jar::getArchiveFile));
                    task.getManifestFile().set(manifestTask.flatMap(GeneratePluginManifestTask::getOutputDirectory).map(directory -> directory.file(QypConstants.PLUGIN_MANIFEST_FILE)));
                    task.getMainClass().set(extension.getMainClass());
                    task.getPatchProviders().set(extension.getPatchProviders());
                }
        );
    }

    /**
     * 注册QYP插件分发包构建任务。
     */
    private TaskProvider<BuildQypTask> registerBuildTask(Project project, QuyveraPluginExtension extension, TaskProvider<Jar> jarTask, TaskProvider<ValidatePluginTask> validateTask, Provider<RegularFile> packageFile) {
        return project.getTasks().register(
                GradlePluginConstants.BUILD_QYP_TASK,
                BuildQypTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("构建加密的Quyvera插件分发包");
                    task.dependsOn(validateTask);
                    configureBuildMetadata(task, extension);
                    configureBuildCrypto(task, extension);
                    task.getJarFile().set(jarTask.flatMap(Jar::getArchiveFile));
                    task.getResourcesDirectory().set(extension.getResourcesDirectory());
                    task.getOutputFile().set(packageFile);
                }
        );
    }

    /**
     * 配置QYP构建元数据。
     */
    private void configureBuildMetadata(BuildQypTask task, QuyveraPluginExtension extension) {
        task.getPluginId().set(extension.getPluginId());
        task.getPluginName().set(extension.getPluginName());
        task.getPluginVersion().set(extension.getPluginVersion());
        task.getPluginDescription().set(extension.getDescription());
        task.getApiVersion().set(extension.getApiVersion());
        task.getMainClass().set(extension.getMainClass());
        task.getAuthors().set(extension.getAuthors());
    }

    /**
     * 配置QYP构建密码学参数。
     */
    private void configureBuildCrypto(BuildQypTask task, QuyveraPluginExtension extension) {
        EncryptionExtension encryption = extension.getEncryption();
        SigningExtension signing = extension.getSigning();
        task.getEncryptionVersion().set(encryption.getCryptoVersion());
        task.getSignatureVersion().set(signing.getCryptoVersion());
        task.getEncryptionKeyId().set(encryption.getKeyId());
        task.getSigningKeyId().set(signing.getKeyId());
        task.getEncryptionKeyFile().set(encryption.getKeyFile());
        task.getSigningPrivateKeyFile().set(signing.getPrivateKeyFile());
        task.getSigningPublicKeyFile().set(signing.getPublicKeyFile());
    }

    /**
     * 注册QYP插件分发包验证任务。
     */
    private void registerVerifyTask(Project project, QuyveraPluginExtension extension, Provider<RegularFile> packageFile) {
        project.getTasks().register(
                GradlePluginConstants.VERIFY_QYP_TASK,
                VerifyQypTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("验证Quyvera插件分发包");
                    task.getPluginId().set(extension.getPluginId());
                    task.getPluginVersion().set(extension.getPluginVersion());
                    task.getSigningKeyId().set(extension.getSigning().getKeyId());
                    task.getSignatureVersion().set(extension.getSigning().getCryptoVersion());
                    task.getSigningPublicKeyFile().set(extension.getSigning().getPublicKeyFile());
                    task.getPackageFile().set(packageFile);
                    task.mustRunAfter(GradlePluginConstants.BUILD_QYP_TASK);
                }
        );
    }

    /**
     * 注册QYP构建产物清理任务。
     */
    private void registerCleanTask(Project project, Provider<RegularFile> packageFile) {
        project.getTasks().register(
                GradlePluginConstants.CLEAN_QYP_TASK,
                CleanQypTask.class,
                task -> {
                    task.setGroup(GradlePluginConstants.TASK_GROUP);
                    task.setDescription("清理当前Quyvera插件分发包");
                    task.getPackageFile().set(packageFile);
                }
        );
    }
}
