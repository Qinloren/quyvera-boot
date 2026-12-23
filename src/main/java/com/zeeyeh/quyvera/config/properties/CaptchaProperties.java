package com.zeeyeh.quyvera.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "quyvera.security.captcha")
public class CaptchaProperties {
    private boolean enabled = true;
    private String siteKey = "";
    private String secretKey = "";
    private String verifyUrl = "https://challenges.cloudflare.com/turnstile/v0/siteverify";
    private String expectedHostname = "";
    private int loginRequiredAfterIpAttempts = 5;
}
