package com.zeeyeh.quyvera.config.properties;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * 登录防护配置属性
 * @author Qinloren
 * @date 2026/12/22 15:06
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "quyvera.auth.login-protection")
public class LoginProtectionProperties {
    private boolean enabled = true;

    @Min(1)
    private int ipMaxAttempts = 30;

    @NotNull
    private Duration ipWindow = Duration.ofMinutes(1);

    @Min(1)
    private int accountMaxFailures = 5;

    @NotNull
    private Duration accountWindow = Duration.ofMinutes(15);

    @AssertTrue(message = "登录保护事件窗口配置不合法")
    public boolean isConfigurationValid() {
        return isValidDuration(ipWindow) && isValidDuration(accountWindow);
    }

    private boolean isValidDuration(Duration duration) {
        return duration != null && duration.compareTo(Duration.ofSeconds(1)) >= 0;
    }
}
