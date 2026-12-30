package com.zeeyeh.quyvera.plugin.runtime.constant;

/**
 * 内存JAR归档相关常量。
 * @author Qinloren
 * @date 2026/12/30 17:25
 */
public final class MemoryJarConstants {

    /**
     * 最大JAR条目数量。
     */
    public static final int MAX_ENTRY_COUNT = 100_000;

    /**
     * 单个归档条目最大字节数。
     */
    public static final long MAX_ENTRY_SIZE = 32L * 1024 * 1024;

    /**
     * JAR解压后最大数据总量。
     */
    public static final long MAX_EXPANDED_SIZE = 256L * 1024 * 1024;

    /**
     * 最大归档条目名称长度。
     */
    public static final int MAX_ENTRY_NAME_LENGTH = 1024;

    /**
     * Java类文件后缀。
     */
    public static final String CLASS_SUFFIX = ".class";

    /**
     * 内存资源URL协议名称。
     */
    public static final String RESOURCE_PROTOCOL = "qyp-memory";

    /**
     * Java多版本JAR条目前缀。
     */
    public static final String MULTI_RELEASE_PREFIX = "META-INF/versions/";

    private MemoryJarConstants() {
    }
}