package com.zeeyeh.quyvera.exceptions;

import cn.hutool.core.text.StrFormatter;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 业务异常
 * @author Qinloren
 * @date 2026/12/21 14:53
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BusinessException extends RuntimeException {

    private boolean translated = true;
    private Integer code;
    private String detailMessage;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getKey());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getKey(), cause);
        this.code = errorCode.getCode();
    }

    public BusinessException(Integer code, Throwable cause) {
        super(cause);
        this.code = code;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public BusinessException(Integer code, String message, Object... args) {
        super(StrFormatter.format(message, args));
        this.code = code;
    }

    public BusinessException(Integer code, String message, Throwable cause, Object... args) {
        super(StrFormatter.format(message, args), cause);
        this.code = code;
    }

    public BusinessException(Integer code, String message, Map<String, Object> args) {
        super(StrFormatter.format(message, args, true));
        this.code = code;
    }

    public BusinessException(Integer code, String message, Throwable cause, Map<String, Object> args) {
        super(StrFormatter.format(message, args, true), cause);
        this.code = code;
    }
}
