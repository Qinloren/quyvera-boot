package com.zeeyeh.quyvera.plugin.weaver.exception;

/**
 * 字节码转换器错误码。
 * @author Qinloren
 * @date 2026/12/31 14:33
 */
public enum WeaverErrorCode {
    AGENT_NOT_INITIALIZED("Weaver Agent尚未初始化"),
    AGENT_INITIALIZATION_FAILED("Weaver Agent初始化失败"),
    RETRANSFORM_UNSUPPORTED("当前JVM不支持类重新转换"),
    TRANSFORMER_NOT_INSTALLED("字节码转换器尚未安装"),
    TRANSFORMER_ALREADY_INSTALLED("字节码转换器已经安装"),
    TRANSFORMER_INSTALL_FAILED("字节码转换器安装失败"),
    TRANSFORMER_UNINSTALL_FAILED("字节码转换器注销失败"),
    TARGET_CLASS_NOT_FOUND("找不到目标类"),
    TARGET_CLASS_FORBIDDEN("禁止转换指定目标类"),
    TARGET_CLASS_NOT_OWNED("目标类不属于宿主"),
    TARGET_CLASS_UNMODIFIABLE("目标类不可修改"),
    TARGET_CLASS_MISMATCH("目标类资源不匹配"),
    CLASS_READ_FAILED("读取目标类失败"),
    CLASS_HIERARCHY_RESOLUTION_FAILED("解析目标类继承层级失败"),
    TARGET_METHOD_UNSUPPORTED("不支持转换指定目标方法"),
    TARGET_METHOD_NOT_FOUND("找不到目标方法"),
    INJECTION_POINT_NOT_FOUND("未命中指定注入位置"),
    DUPLICATE_PATCH("存在重复注入规则"),
    TRANSFORM_FAILED("字节码转换失败"),
    TRANSFORM_NOT_CONFIRMED("字节码转换结果未确认"),
    RETRANSFORM_FAILED("字节码重新转换失败"),
    ROLLBACK_FAILED("字节码转换回滚失败，请重启宿主"),
    WEAVER_BROKEN("字节码转换器状态异常，请重启宿主"),
    AGENT_ACCESS_FAILED("无法访问Weaver Agent"),
    TARGET_CLASS_LINKAGE_FAILED("目标类链接失败"),
    TARGET_CLASS_FORMAT_INVALID("目标类字节码格式不合法"),
    TARGET_CLASS_VERIFICATION_FAILED("目标类字节码验证失败"),
    HIERARCHY_CLASS_NOT_FOUND("找不到继承层级中的类"),
    HIERARCHY_CLASS_NAME_MISMATCH("继承层级中的类资源名称不匹配"),
    HIERARCHY_CLASS_READ_FAILED("读取继承层级中的类失败"),
    BYTECODE_GENERATION_FAILED("生成转换后的字节码失败"),
    ;

    private final String message;

    WeaverErrorCode(String message) {
        this.message = message;
    }

    /**
     * 获取错误提示。
     *
     * @return 错误提示
     */
    public String getMessage() {
        return message;
    }
}