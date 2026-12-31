package com.zeeyeh.quyvera.plugin.pkg.exception;

/**
 * QYP插件分发包错误类型。
 * @author Qinloren
 * @date 2026/12/30 14:48
 */
public enum QypErrorCode {
    INVALID_PACKAGE("插件分发包不合法"),
    PACKAGE_NOT_FOUND("插件分发包不存在"),
    PACKAGE_FILE_INVALID("插件分发包不是普通文件"),
    PACKAGE_EMPTY("插件分发包内容为空"),
    PACKAGE_TOO_LARGE("插件分发包超过大小限制"),
    PACKAGE_READ_FAILED("插件分发包读取失败"),
    PACKAGE_WRITE_FAILED("插件分发包写入失败"),
    PACKAGE_OUTPUT_ALREADY_EXISTS("目标插件分发包已经存在"),
    PACKAGE_EXTENSION_INVALID("插件分发包输出扩展名不合法"),
    UNSUPPORTED_FORMAT_VERSION("不支持的QYP协议版本"),
    UNSUPPORTED_ALGORITHM("不支持的密码学协议"),
    UNSUPPORTED_ENCRYPTION_VERSION("不支持的插件加密协议版本"),
    UNSUPPORTED_SIGNATURE_VERSION("不支持的插件签名协议版本"),
    INVALID_MANIFEST("插件分发描述文件不合法"),
    MANIFEST_EMPTY("插件分发描述文件为空"),
    MANIFEST_SIZE_EXCEEDED("插件分发描述文件超过大小限制"),
    MANIFEST_ENCODING_INVALID("插件分发描述文件不是合法UTF-8编码"),
    MANIFEST_PARSE_FAILED("插件分发描述文件解析失败"),
    MANIFEST_SERIALIZE_FAILED("插件分发描述文件序列化失败"),
    METADATA_MISMATCH("插件内外元数据不一致"),
    ARCHIVE_FORMAT_INVALID("插件ZIP归档格式不合法"),
    ARCHIVE_ENTRY_COUNT_EXCEEDED("插件归档条目数量超过限制"),
    ARCHIVE_EXPANDED_SIZE_EXCEEDED("插件归档解压数据超过限制"),
    MISSING_ENTRY("插件归档缺少必要条目"),
    DUPLICATE_ENTRY("插件归档存在重复条目"),
    INVALID_ENTRY("插件归档条目不合法"),
    ENTRY_NAME_INVALID("插件归档条目名称不合法"),
    ENTRY_UNSUPPORTED("插件归档包含不支持的条目"),
    ENTRY_DIRECTORY_UNSUPPORTED("插件归档不允许包含目录条目"),
    ENTRY_SIZE_INVALID("插件归档条目大小不合法"),
    ENTRY_SIZE_EXCEEDED("插件归档条目大小超过限制"),
    ENTRY_EMPTY("插件归档必要条目不能为空"),
    ENTRY_LENGTH_MISMATCH("插件归档条目实际长度不一致"),
    ENTRY_CRC_MISMATCH("插件归档条目CRC校验失败"),
    INVALID_KEY("插件密钥不合法"),
    KEY_NOT_FOUND("未找到对应的插件解密密钥"),
    UNTRUSTED_SIGNER("插件签名公钥不受信任"),
    KEY_EXPORT_UNSUPPORTED("当前插件密钥不支持导出"),
    KEY_ENCODED_EMPTY("插件密钥编码数据为空"),
    KEY_BASE64_INVALID("插件密钥Base64编码不合法"),
    KEY_ENCODED_SIZE_EXCEEDED("密钥编码数据长度超过限制"),
    ENCRYPTION_KEY_GENERATION_FAILED("插件加密密钥生成失败"),
    ENCRYPTION_KEY_LENGTH_INVALID("插件加密密钥长度不合法"),
    ENCRYPTION_KEY_ALGORITHM_INVALID("插件加密密钥算法不合法"),
    SIGNING_KEY_PAIR_GENERATION_FAILED("插件签名密钥对生成失败"),
    SIGNING_PRIVATE_KEY_INVALID("插件签名私钥不合法"),
    SIGNING_PUBLIC_KEY_INVALID("插件签名公钥不合法"),
    SIGNING_KEY_ALGORITHM_INVALID("插件签名密钥算法不合法"),
    ENCRYPTION_FAILED("插件载荷加密失败"),
    DECRYPTION_FAILED("插件载荷解密失败"),
    PAYLOAD_AUTHENTICATION_FAILED("插件载荷认证失败，请检查密钥或分发包"),
    PLAINTEXT_EMPTY("插件明文载荷为空"),
    PLAINTEXT_SIZE_EXCEEDED("插件明文载荷超过大小限制"),
    CIPHERTEXT_LENGTH_INVALID("插件加密载荷长度不合法"),
    CIPHERTEXT_SIZE_EXCEEDED("插件加密载荷超过大小限制"),
    SIGNATURE_FAILED("插件数字签名生成失败"),
    INVALID_SIGNATURE("插件数字签名验证失败"),
    SIGNATURE_VERIFICATION_FAILED("插件数字签名验证过程发生异常"),
    DIGEST_MISMATCH("插件文件摘要不匹配"),
    PAYLOAD_DIGEST_MISMATCH("插件加密载荷摘要不匹配"),
    PAYLOAD_LENGTH_MISMATCH("插件加密载荷实际长度与声明不一致"),
    RESOURCE_DIGEST_MISMATCH("插件附加资源摘要不匹配"),
    RESOURCE_DECLARATION_MISMATCH("插件附加资源与描述文件声明不一致"),
    JAR_FILE_NOT_FOUND("原始插件JAR文件不存在"),
    JAR_FILE_INVALID("原始插件JAR文件不合法"),
    JAR_FILE_EMPTY("原始插件JAR文件为空"),
    JAR_FILE_SIZE_EXCEEDED("原始插件JAR文件超过大小限制"),
    JAR_FILE_READ_FAILED("原始插件JAR文件读取失败"),
    IO_ERROR("插件分发包IO操作失败"),
    MANIFEST_PLUGIN_METADATA_INVALID("插件基础元数据不合法"),
    MANIFEST_PAYLOAD_INVALID("插件载荷描述信息不合法"),
    MANIFEST_SIGNATURE_INVALID("插件签名描述信息不合法"),
    MANIFEST_RESOURCES_INVALID("插件附加资源描述信息不合法"),
    MANIFEST_AUTHORS_INVALID("插件作者信息不合法"),
    MANIFEST_ID_INVALID("插件或密钥ID格式不合法"),
    MANIFEST_DIGEST_INVALID("插件文件摘要格式不合法"),
    ENCRYPTION_KEY_ALREADY_REGISTERED("插件解密密钥已注册"),
    TRUSTED_KEY_ALREADY_REGISTERED("插件可信签名公钥已注册"),
    ;

    private final String message;

    QypErrorCode(String message) {
        this.message = message;
    }

    /**
     * 获取安全的错误提示。
     *
     * @return 错误提示
     */
    public String getMessage() {
        return message;
    }
}