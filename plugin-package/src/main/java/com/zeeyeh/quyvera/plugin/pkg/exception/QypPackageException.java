package com.zeeyeh.quyvera.plugin.pkg.exception;

import java.util.Objects;

/**
 * QYP插件分发包异常。
 * @author Qinloren
 * @date 2026/12/30 14:48
 */
public class QypPackageException extends RuntimeException {
    private final QypErrorCode code;

    public QypPackageException(QypErrorCode code, String message) {
        super(message);
        this.code = Objects.requireNonNull(code, "错误类型不能为空");
    }

    public QypPackageException(QypErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code, "错误类型不能为空");
    }

    public QypErrorCode getCode() {
        return code;
    }
}
