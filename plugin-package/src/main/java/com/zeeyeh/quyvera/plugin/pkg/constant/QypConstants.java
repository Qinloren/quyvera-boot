package com.zeeyeh.quyvera.plugin.pkg.constant;

/**
 * QYP插件分发包协议常量
 * @author Qinloren
 * @date 2026/12/30 14:44
 */
public final class QypConstants {

    /**
     * 当前分发包协议版本
     */
    public static final int FORMAT_VERSION = 1;

    /**
     * 插件分发包扩展名
     */
    public static final String FILE_EXTENSION = ".qyp";

    /**
     * 插件描述文件名称
     */
    public static final String MANIFEST_FILE = "manifest.json";

    /**
     * 插件本体文件名
     */
    public static final String PAYLOAD_FILE = "payload.bin";

    /**
     * 插件签名文件名称
     */
    public static final String SIGNATURE_FILE = "signature.sig";

    /**
     * 插件内部描述文件名称
     */
    public static final String PLUGIN_MANIFEST_FILE = "META-INF/quyvera/plugin.yml";

    /**
     * 最大明文JAR文件大小。
     */
    public static final long MAX_JAR_SIZE = 50L * 1024 * 1024;

    /**
     * 最大插件分发包大小。
     */
    public static final long MAX_PACKAGE_SIZE = 64L * 1024 * 1024;

    /**
     * 最大描述文件大小。
     */
    public static final long MAX_MANIFEST_SIZE = 256L * 1024;

    /**
     * 最大数字签名文件大小。
     */
    public static final long MAX_SIGNATURE_SIZE = 16L * 1024;

    /**
     * 单个附加资源最大大小。
     */
    public static final long MAX_RESOURCE_SIZE = 2L * 1024 * 1024;

    /**
     * 最大归档解压数据总量。
     */
    public static final long MAX_EXPANDED_SIZE = 64L * 1024 * 1024;

    /**
     * 最大归档条目数量。
     */
    public static final int MAX_ENTRY_COUNT = 32;

    /**
     * 最大加密载荷大小，预留密码学协议开销。
     */
    public static final long MAX_PAYLOAD_SIZE = 52L * 1024 * 1024;

    /**
     * 最大文件名称长度。
     */
    public static final int MAX_ENTRY_NAME_LENGTH = 128;

    /**
     * 默认加密协议版本。
     */
    public static final int DEFAULT_ENCRYPTION_VERSION = 1;

    /**
     * 默认签名协议版本。
     */
    public static final int DEFAULT_SIGNATURE_VERSION = 1;

    /**
     * 最大Base64编码密钥字符数量。
     */
    public static final int MAX_ENCODED_KEY_LENGTH = 16 * 1024;

    /**
     * 最大JAR条目数量。
     */
    public static final int MAX_JAR_ENTRY_COUNT = 100_000;

    /**
     * 单个归档条目最大字节数。
     */
    public static final long MAX_JAR_ENTRY_SIZE = 32L * 1024 * 1024;

    /**
     * JAR解压后最大数据总量。
     */
    public static final long MAX_JAR_EXPANDED_SIZE = 256L * 1024 * 1024;

    /**
     * 最大归档条目名称长度。
     */
    public static final int MAX_JAR_ENTRY_NAME_LENGTH = 1024;
    public static final String JAR_MULTI_RELEASE_PREFIX = "META-INF/versions/";

    private QypConstants() {
    }
}
