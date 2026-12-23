package com.zeeyeh.quyvera.exceptions;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

/**
 * 登录请求频繁异常
 * @author Qinloren
 * @date 2026/12/22 15:12
 */
@Getter
public class LoginRateLimitException extends AuthenticationException {
    private final long retryAfterSeconds;

    public LoginRateLimitException(long retryAfterSeconds) {
        super("登录请求过于频繁，请稍后重试");
        this.retryAfterSeconds = Math.max(1L, retryAfterSeconds);
    }
}
