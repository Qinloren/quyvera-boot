package com.zeeyeh.quyvera.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Data
@Component
@ConfigurationProperties(prefix = "quyvera.auth.registration")
public class RegistrationProperties {
    private boolean enabled = true;
    private int ipMaxAttempts = 10;
    private Duration ipWindow = Duration.ofHours(1);
    private Duration emailCodeTtl = Duration.ofMinutes(5);
    private Duration emailResendInterval = Duration.ofSeconds(60);
    private int emailIpMaxSends = 5;
    private Duration emailIpWindow = Duration.ofHours(1);
    private int emailCodeLength = 6;
    private String codePepper = "";
    private String fromAddress = "";
}
