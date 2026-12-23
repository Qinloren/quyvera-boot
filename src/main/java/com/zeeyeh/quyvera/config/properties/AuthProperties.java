package com.zeeyeh.quyvera.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 认证配置
 * @author Qinloren
 * @date 2026/12/21 16:11
 */
@Data
@Component
@ConfigurationProperties(prefix = "quyvera.auth")
public class AuthProperties {

    /**
     * 是否启用登录认证功能
     */
    private boolean enabled = false;

    /**
     * session超时
     */
    private Duration sessionTimeout = Duration.ofDays(7);

    /**
     * sse超时
     */
    private Duration sseTimeout = Duration.ofMinutes(30);

    /**
     * 健康状态检查间隔
     */
    private Duration heartbeatInterval = Duration.ofSeconds(30);

    /**
     * 单个会话最大连接数
     */
    private int maxSseConnections = 5;
}
