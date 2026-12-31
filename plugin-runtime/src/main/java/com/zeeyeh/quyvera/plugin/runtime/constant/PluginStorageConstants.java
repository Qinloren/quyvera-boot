package com.zeeyeh.quyvera.plugin.runtime.constant;

/**
 * @author Qinloren
 * @date 2026/12/30 18:29
 */
public final class PluginStorageConstants {

    public static final String PACKAGES_DIRECTORY = "packages";

    public static final String DATA_DIRECTORY = "data";

    public static final String SECURITY_DIRECTORY = "security";

    public static final String TRUST_DIRECTORY = "trust";

    public static final String REGISTRY_FILE = "registry.json";

    public static final String ENABLED_FILE = "enabled.list";

    public static final String ENCRYPTION_KEYSTORE_FILE = "encryption.p12";

    public static final String KEYSTORE_TYPE = "PKCS12";

    public static final String PUBLIC_KEY_SUFFIX = ".pub";

    public static final long MAX_REGISTRY_SIZE = 4L * 1024 * 1024;

    public static final int MAX_REGISTRY_ENTRIES = 10_000;

    public static final int MAX_PUBLIC_KEY_SIZE = 16 * 1024;

    public static final int COPY_BUFFER_SIZE = 8192;

    /**
     * 插件密钥库最大文件大小。
     */
    public static final int MAX_KEYSTORE_SIZE = 16 * 1024 * 1024;

    private PluginStorageConstants() {
    }
}