package com.zeeyeh.quyvera.plugin.gradle.constant;

/**
 * Quyvera Gradle插件常量。
 * @author Qinloren
 * @date 2026/12/30 16:11
 */
public final class GradlePluginConstants {

    public static final String EXTENSION_NAME = "quyvera";

    public static final String TASK_GROUP = "quyvera";

    public static final String GENERATE_KEYS_TASK = "generatePluginKeys";

    public static final String GENERATE_MANIFEST_TASK = "generatePluginManifest";

    public static final String VALIDATE_PLUGIN_TASK = "validatePlugin";

    public static final String BUILD_QYP_TASK = "buildQyp";

    public static final String VERIFY_QYP_TASK = "verifyQyp";

    public static final String CLEAN_QYP_TASK = "cleanQyp";

    public static final String DEFAULT_KEY_DIRECTORY = ".quyvera/keys";

    public static final String ENCRYPTION_KEY_FILE = "encryption.key";

    public static final String SIGNING_PRIVATE_KEY_FILE = "signing-private.key";

    public static final String SIGNING_PUBLIC_KEY_FILE = "signing-public.key";

    public static final String GENERATED_RESOURCES_DIRECTORY = "generated/quyvera/resources";

    public static final String DISTRIBUTION_DIRECTORY = "distributions";

    private GradlePluginConstants() {
    }
}