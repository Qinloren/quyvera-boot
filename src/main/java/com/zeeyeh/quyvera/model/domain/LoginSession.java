package com.zeeyeh.quyvera.model.domain;

import java.time.Instant;
import java.util.Set;

/**
 * 登录会话
 * @param sessionId 会话Id
 * @param userId 用户Id
 * @param username 用户名
 * @param authorities 权限列表
 * @param deviceName 设备名称
 * @param ip 登录Ip
 * @param loginAt 登录时间
 * @param expiresAt 有效期
 * @author Qinloren
 * @date 2026/12/21 16:14
 */
public record LoginSession(
        String sessionId,
        Long userId,
        String username,
        Set<String> authorities,
        String deviceName,
        String ip,
        Instant loginAt,
        Instant expiresAt,
        Long authVersion
) {
}
