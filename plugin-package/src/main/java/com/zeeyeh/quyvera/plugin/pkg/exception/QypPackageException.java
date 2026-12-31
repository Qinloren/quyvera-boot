package com.zeeyeh.quyvera.plugin.pkg.exception;

import java.io.Serial;
import java.util.Objects;

/**
 * QYP插件分发包异常。
 * @author Qinloren
 * @date 2026/12/30 14:48
 */
public class QypPackageException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final QypErrorCode code;

    public QypPackageException(QypErrorCode code) {
        this(code, code.getMessage(), null);
    }

    public QypPackageException(QypErrorCode code, Throwable cause) {
        this(code, code.getMessage(), cause);
    }

    public QypPackageException(QypErrorCode code, String message) {
        this(code, message, null);
    }

    public QypPackageException(QypErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code, "错误类型不能为空");
    }

    /**
     * 获取QYP错误码。
     *
     * @return 错误码
     */
    public QypErrorCode getCode() {
        return code;
    }

    /**
     * 获取QYP错误码。
     *
     * @return 错误码
     */
    public QypErrorCode getErrorCode() {
        return code;
    }
}