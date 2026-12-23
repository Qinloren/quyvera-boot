package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.config.properties.CaptchaProperties;
import com.zeeyeh.quyvera.exceptions.CaptchaVerificationException;
import com.zeeyeh.quyvera.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudflareTurnstileServiceImpl implements CaptchaService {
    private final RestClient restClient;
    private final CaptchaProperties properties;

    @Override
    public void verify(String token, String remoteIp) {
        if (!properties.isEnabled()) return;
        if (token == null || token.isBlank()) {
            throw new CaptchaVerificationException("请完成人机验证");
        }
        if (properties.getSecretKey() == null || properties.getSecretKey().isBlank()) {
            throw new AuthenticationServiceException("Turnstile Secret Key 未配置");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("secret", properties.getSecretKey());
        form.add("response", token);
        if (remoteIp != null && !remoteIp.isBlank()) form.add("remoteip", remoteIp);

        try {
            Map<?, ?> result = restClient
                    .post()
                    .uri(properties.getVerifyUrl())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);

            if (result == null || !Boolean.TRUE.equals(result.get("success"))) {
                throw new CaptchaVerificationException("人机验证失败，请重试");
            }
            String expectedHostname = properties.getExpectedHostname();
            Object hostname = result.get("hostname");
            if (expectedHostname != null && !expectedHostname.isBlank()
                    && !expectedHostname.equalsIgnoreCase(String.valueOf(hostname))) {
                throw new CaptchaVerificationException("人机验证来源不合法");
            }
        } catch (RestClientException e) {
            throw new AuthenticationServiceException("人机验证服务暂时不可用", e);
        }
    }
}
