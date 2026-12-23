package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.util.StrUtil;
import com.zeeyeh.quyvera.config.properties.AuthProperties;
import com.zeeyeh.quyvera.model.domain.LoginSession;
import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.service.LoginSessionService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qinloren
 * @date 2026/12/21 16:39
 */
@Service
@RequiredArgsConstructor
public class LoginSessionServiceImpl implements LoginSessionService {

    private static final String SESSION_PREFIX =
            "auth:session:";

    private static final String USER_SESSIONS_PREFIX =
            "auth:user:sessions:";

    private static final String EVENT_CHANNEL =
            "auth:session:events";

    private final StringRedisTemplate redisTemplate;

    private final JsonMapper jsonMapper;

    private final AuthProperties authProperties;
    private final UserService userService;

    /**
     * 创建登录会话。
     */
    public LoginVo create(
            SecurityUser user,
            String deviceName,
            String ip
    ) {
        String token = TokenUtil.generate();
        String sessionId = TokenUtil.hash(token);

        Instant now = Instant.now();
        Duration ttl = authProperties.getSessionTimeout();
        Instant expiresAt = now.plus(ttl);

        Set<String> authorities = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        LoginSession session = new LoginSession(
                sessionId,
                user.getId(),
                user.getUsername(),
                authorities,
                deviceName,
                ip,
                now,
                expiresAt,
                user.getAuthVersion()
        );

        redisTemplate.opsForValue().set(
                SESSION_PREFIX + sessionId,
                jsonMapper.writeValueAsString(session),
                ttl
        );

        redisTemplate.opsForSet().add(
                USER_SESSIONS_PREFIX + user.getId(),
                sessionId
        );

        return new LoginVo(
                token,
                "Bearer",
                expiresAt
        );
    }

    /**
     * 根据客户端 Token 查询登录会话。
     */
    public LoginSession findByToken(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }

        return findById(TokenUtil.hash(token));
    }

    /**
     * 根据内部会话 ID 查询登录会话。
     */
    public LoginSession findById(String sessionId) {
        String json = redisTemplate.opsForValue()
                .get(SESSION_PREFIX + sessionId);

        if (json == null) {
            return null;
        }

        LoginSession session =
                jsonMapper.readValue(json, LoginSession.class);

        if (!session.expiresAt().isAfter(Instant.now())) {
            return null;
        }

        return session;
    }

    /**
     * 判断登录会话是否有效。
     */
    public boolean isActive(String sessionId) {
        return this.isValid(this.findById(sessionId));
    }

    @Override
    public boolean isValid(LoginSession session) {
        if (session == null
                || session.userId() == null
                || session.authVersion() == null
                || session.expiresAt() == null
                || !session.expiresAt().isAfter(Instant.now())) {
            return false;
        }

        User user = userService.lambdaQuery()
                .select(
                        User::getId,
                        User::getStatus,
                        User::getAuthVersion,
                        User::getDeleted
                )
                .eq(User::getId, session.userId())
                .one();

        return user != null
                && Boolean.FALSE.equals(user.getDeleted())
                && user.getStatus() == UserStatus.NORMAL
                && Objects.equals(
                user.getAuthVersion(),
                session.authVersion()
        );
    }

    /**
     * 撤销指定会话。
     */
    public void revoke(String sessionId) {
        LoginSession session = findById(sessionId);

        redisTemplate.delete(SESSION_PREFIX + sessionId);

        if (session != null) {
            redisTemplate.opsForSet().remove(
                    USER_SESSIONS_PREFIX + session.userId(),
                    sessionId
            );
        }

        redisTemplate.convertAndSend(
                EVENT_CHANNEL,
                sessionId
        );
    }

    /**
     * 查询用户的所有有效登录会话。
     */
    public List<LoginSession> listByUserId(Long userId) {
        String key = USER_SESSIONS_PREFIX + userId;

        Set<String> sessionIds =
                redisTemplate.opsForSet().members(key);

        if (sessionIds == null || sessionIds.isEmpty()) {
            return List.of();
        }

        List<LoginSession> sessions = new ArrayList<>();

        for (String sessionId : sessionIds) {
            LoginSession session = findById(sessionId);

            if (session == null) {
                redisTemplate.opsForSet().remove(key, sessionId);
                continue;
            }

            sessions.add(session);
        }

        return sessions;
    }

    /**
     * 撤销用户的所有登录会话。
     */
    public void revokeAll(Long userId) {
        listByUserId(userId).forEach(
                session -> revoke(session.sessionId())
        );
    }
}