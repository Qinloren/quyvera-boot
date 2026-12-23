package com.zeeyeh.quyvera.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.zeeyeh.quyvera.config.properties.CaptchaProperties;
import com.zeeyeh.quyvera.config.properties.LoginProtectionProperties;
import com.zeeyeh.quyvera.exceptions.LoginRateLimitException;
import com.zeeyeh.quyvera.service.LoginProtectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 登录保护 Service服务接口
 * @author Qinloren
 * @date 2026/12/22 15:14
 */
@Service
@RequiredArgsConstructor
public class LoginProtectionServiceImpl implements LoginProtectionService {

    private static final String IP_PREFIX =
            "auth:login:attempt:ip:";

    private static final String ACCOUNT_PREFIX =
            "auth:login:fail:user:";

    private final StringRedisTemplate redisTemplate;

    private final LoginProtectionProperties properties;
    private final CaptchaProperties captchaProperties;

    @Override
    public void checkIp(String ip) {
        if (!properties.isEnabled()) {
            return;
        }

        String key = IP_PREFIX + DigestUtil.sha256Hex(
                ip == null || ip.isBlank() ? "unknown" : ip
        );

        try {
            long attempts = increment(
                    key,
                    properties.getIpWindow()
            );

            if (attempts > properties.getIpMaxAttempts()) {
                throw new LoginRateLimitException(
                        getRetryAfter(
                                key,
                                properties.getIpWindow()
                        )
                );
            }
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }

    @Override
    public boolean isCaptchaRequired(String ip) {
        if (!properties.isEnabled()) return false;
        String key = IP_PREFIX + DigestUtil.sha256Hex(ip == null || ip.isBlank() ? "unknown" : ip);
        try {
            String value = redisTemplate.opsForValue().get(key);
            return value != null && Long.parseLong(value) >= captchaProperties.getLoginRequiredAfterIpAttempts();
        } catch (DataAccessException | NumberFormatException e) {
            throw unavailable(e);
        }
    }

    @Override
    public void checkAccount(Long userId) {
        if (!properties.isEnabled()) {
            return;
        }

        String key = ACCOUNT_PREFIX + userId;

        try {
            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                return;
            }

            long failures = Long.parseLong(value);

            Long ttl = redisTemplate.getExpire(
                    key,
                    TimeUnit.MILLISECONDS
            );

            if (ttl == null) {
                throw new AuthenticationServiceException(
                        "登录保护计数器异常"
                );
            }

            // Key 已经过期。
            if (ttl == -2L) {
                return;
            }

            // 修复没有有效期的计数器。
            if (ttl == -1L) {
                redisTemplate.expire(
                        key,
                        properties.getAccountWindow()
                );
            }

            if (failures >= properties.getAccountMaxFailures()) {
                throw new LoginRateLimitException(
                        getRetryAfter(
                                key,
                                properties.getAccountWindow()
                        )
                );
            }
        } catch (DataAccessException | NumberFormatException e) {
            throw unavailable(e);
        }
    }

    @Override
    public void recordFailure(Long userId) {
        if (!properties.isEnabled()) {
            return;
        }

        String key = ACCOUNT_PREFIX + userId;

        try {
            increment(
                    key,
                    properties.getAccountWindow()
            );
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }

    @Override
    public void clearFailures(Long userId) {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            redisTemplate.delete(ACCOUNT_PREFIX + userId);
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }

    /**
     * 创建带有效期的计数器，或者增加已有计数器。
     */
    private long increment(String key, Duration window) {
        Boolean created = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", window);

        if (Boolean.TRUE.equals(created)) {
            return 1L;
        }

        Long count = redisTemplate.opsForValue()
                .increment(key);

        if (count == null) {
            throw new AuthenticationServiceException(
                    "登录保护计数器异常"
            );
        }

        // 防止 Key 在 SET NX 与 INCR 之间过期，
        // 导致 INCR 重新创建没有 TTL 的计数器。
        Long ttl = redisTemplate.getExpire(
                key,
                TimeUnit.MILLISECONDS
        );

        if (Long.valueOf(-1L).equals(ttl)) {
            redisTemplate.expire(key, window);
        }

        return count;
    }

    /**
     * 获取距离解除限制的剩余秒数。
     */
    private long getRetryAfter(String key, Duration fallback) {
        Long ttl = redisTemplate.getExpire(
                key,
                TimeUnit.MILLISECONDS
        );

        if (ttl == null || ttl < 0) {
            return Math.max(1L, fallback.toSeconds());
        }

        return Math.max(
                1L,
                (ttl + 999L) / 1000L
        );
    }

    private AuthenticationServiceException unavailable(
            Throwable cause
    ) {
        return new AuthenticationServiceException(
                "登录保护服务暂时不可用",
                cause
        );
    }
}
