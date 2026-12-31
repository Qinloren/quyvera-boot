package com.zeeyeh.quyvera.plugin.runtime.exception;

import java.io.Serial;

/**
 * 插件运行时异常。
 * @author Qinloren
 * @date 2026/12/31 14:01
 */
public final class PluginRuntimeException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final PluginRuntimeErrorCode errorCode;

    public PluginRuntimeException(PluginRuntimeErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public PluginRuntimeException(PluginRuntimeErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public PluginRuntimeException(PluginRuntimeErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public PluginRuntimeException(PluginRuntimeErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * 获取插件运行时错误码。
     *
     * @return 错误码
     */
    public PluginRuntimeErrorCode getErrorCode() {
        return errorCode;
    }
}