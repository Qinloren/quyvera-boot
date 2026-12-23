package com.zeeyeh.quyvera.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.zeeyeh.quyvera.config.properties.RegistrationProperties;
import com.zeeyeh.quyvera.exceptions.LoginRateLimitException;
import com.zeeyeh.quyvera.service.RegistrationProtectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RegistrationProtectionServiceImpl implements RegistrationProtectionService {
    private static final String PREFIX = "auth:register:ip:";
    private final StringRedisTemplate redis;
    private final RegistrationProperties properties;

    @Override
    public void checkIp(String ip) {
        if (!properties.isEnabled()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "注册功能暂不可用");
        String key = PREFIX + DigestUtil.sha256Hex(ip == null || ip.isBlank() ? "unknown" : ip);
        try {
            Boolean created = redis.opsForValue().setIfAbsent(key, "1", properties.getIpWindow());
            Long count = Boolean.TRUE.equals(created) ? 1L : redis.opsForValue().increment(key);
            if (count == null) throw new AuthenticationServiceException("注册限流计数器异常");
            Long ttl = redis.getExpire(key);
            if (ttl != null && ttl == -1L) redis.expire(key, properties.getIpWindow());
            if (count > properties.getIpMaxAttempts()) {
                long retry = redis.getExpire(key);
                throw new LoginRateLimitException(Math.max(1L, retry));
            }
        } catch (DataAccessException e) {
            throw new AuthenticationServiceException("注册保护服务暂时不可用", e);
        }
    }
}
