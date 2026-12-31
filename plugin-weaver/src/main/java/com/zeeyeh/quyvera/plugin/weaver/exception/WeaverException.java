package com.zeeyeh.quyvera.plugin.weaver.exception;

import java.io.Serial;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/12/31 14:34
 */
public final class WeaverException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final WeaverErrorCode errorCode;

    public WeaverException(WeaverErrorCode errorCode) {
        this(errorCode, errorCode.getMessage(), null);
    }

    public WeaverException(WeaverErrorCode errorCode, Throwable cause) {
        this(errorCode, errorCode.getMessage(), cause);
    }

    public WeaverException(WeaverErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public WeaverException(WeaverErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = Objects.requireNonNull(errorCode, "字节码转换错误码不能为空");
    }

    /**
     * 获取字节码转换器错误码。
     *
     * @return 错误码
     */
    public WeaverErrorCode getErrorCode() {
        return errorCode;
    }
}