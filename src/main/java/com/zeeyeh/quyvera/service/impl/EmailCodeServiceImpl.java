package com.zeeyeh.quyvera.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.zeeyeh.quyvera.config.properties.RegistrationProperties;
import com.zeeyeh.quyvera.exceptions.EmailCodeException;
import com.zeeyeh.quyvera.exceptions.LoginRateLimitException;
import com.zeeyeh.quyvera.service.CaptchaService;
import com.zeeyeh.quyvera.service.EmailCodeService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmailCodeServiceImpl implements EmailCodeService {
    private static final String CODE_PREFIX = "auth:email:register:code:";
    private static final String SEND_PREFIX = "auth:email:register:send:";
    private static final String IP_SEND_PREFIX = "auth:email:register:send-ip:";
    private static final String FAIL_PREFIX = "auth:email:register:fail:";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate redis;
    private final JavaMailSender mailSender;
    private final CaptchaService captchaService;
    private final RegistrationProperties properties;

    @Override
    public void sendRegistrationCode(String email, String captchaToken, String remoteIp) {
        if (!properties.isEnabled()) throw new EmailCodeException("注册功能暂不可用");
        String normalized = normalize(email);
        if (properties.getCodePepper() == null || properties.getCodePepper().isBlank()) {
            throw new AuthenticationServiceException("邮箱验证码摘要密钥未配置");
        }
        captchaService.verify(captchaToken, remoteIp);
        String emailHash = DigestUtil.sha256Hex(normalized);
        String emailSendKey = SEND_PREFIX + emailHash;
        String ipSendKey = IP_SEND_PREFIX + DigestUtil.sha256Hex(remoteIp == null ? "unknown" : remoteIp);
        try {
            Boolean ipCreated = redis.opsForValue().setIfAbsent(ipSendKey, "1", properties.getEmailIpWindow());
            Long ipCount = Boolean.TRUE.equals(ipCreated) ? 1L : redis.opsForValue().increment(ipSendKey);
            if (ipCount == null) throw new AuthenticationServiceException("邮件发送计数器异常");
            Long ipTtl = redis.getExpire(ipSendKey);
            if (ipTtl != null && ipTtl == -1L) redis.expire(ipSendKey, properties.getEmailIpWindow());
            if (ipCount > properties.getEmailIpMaxSends()) {
                long retry = redis.getExpire(ipSendKey);
                throw new LoginRateLimitException(Math.max(1L, retry));
            }
            Boolean emailAllowed = redis.opsForValue().setIfAbsent(emailSendKey, "1", properties.getEmailResendInterval());
            if (Boolean.FALSE.equals(emailAllowed)) {
                throw new LoginRateLimitException(Math.max(1, properties.getEmailResendInterval().toSeconds()));
            }

            String code = generateCode(properties.getEmailCodeLength());
            redis.opsForValue().set(CODE_PREFIX + emailHash, digest(normalized, code), properties.getEmailCodeTtl());
            redis.delete(FAIL_PREFIX + emailHash);
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
                if (properties.getFromAddress() == null || properties.getFromAddress().isBlank()) {
                    throw new IllegalStateException("MAIL_FROM 或 MAIL_USERNAME 未配置");
                }
                helper.setFrom(properties.getFromAddress());
                helper.setTo(normalized);
                helper.setSubject("Quyvera 注册验证码");
                helper.setText("你的注册验证码是：" + code + "。有效期 "
                        + properties.getEmailCodeTtl().toMinutes() + " 分钟，请勿向他人透露。", false);
                mailSender.send(message);
            } catch (Exception e) {
                redis.delete(CODE_PREFIX + emailHash);
                redis.delete(emailSendKey);
                throw e;
            }
        } catch (LoginRateLimitException e) {
            throw e;
        } catch (DataAccessException e) {
            throw new AuthenticationServiceException("邮箱验证码服务暂时不可用", e);
        } catch (MailException e) {
            throw new AuthenticationServiceException("邮件服务暂时不可用，请检查 SMTP 配置", e);
        } catch (Exception e) {
            if (e instanceof AuthenticationServiceException serviceException) throw serviceException;
            throw new AuthenticationServiceException("邮件服务暂时不可用，请检查 SMTP 配置", e);
        }
    }

    @Override
    public void verifyRegistrationCode(String email, String code) {
        if (!properties.isEnabled()) throw new EmailCodeException("注册功能暂不可用");
        String normalized = normalize(email);
        if (code == null || !code.matches("\\d{6}")) throw new EmailCodeException("邮箱验证码错误或已过期");
        String key = CODE_PREFIX + DigestUtil.sha256Hex(normalized);
        try {
            String saved = redis.opsForValue().get(key);
            String expected = digest(normalized, code);
            if (saved == null) throw new EmailCodeException("邮箱验证码错误或已过期，请重新获取");
            if (!MessageDigest.isEqual(saved.getBytes(StandardCharsets.UTF_8), expected.getBytes(StandardCharsets.UTF_8))) {
                String failKey = FAIL_PREFIX + DigestUtil.sha256Hex(normalized);
                Long failures = redis.opsForValue().increment(failKey);
                if (failures != null && failures == 1L) redis.expire(failKey, properties.getEmailCodeTtl());
                if (failures != null && failures >= 5L) {
                    redis.delete(key);
                    redis.delete(failKey);
                }
                throw new EmailCodeException("邮箱验证码错误或已过期");
            }
            String consumed = redis.opsForValue().getAndDelete(key);
            redis.delete(FAIL_PREFIX + DigestUtil.sha256Hex(normalized));
            if (consumed == null || !MessageDigest.isEqual(consumed.getBytes(StandardCharsets.UTF_8), expected.getBytes(StandardCharsets.UTF_8))) {
                throw new EmailCodeException("邮箱验证码已使用，请重新获取");
            }
        } catch (DataAccessException e) {
            throw new AuthenticationServiceException("邮箱验证码服务暂时不可用", e);
        }
    }

    private String normalize(String email) {
        if (email == null || email.isBlank()) throw new EmailCodeException("邮箱不能为空");
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateCode(int length) {
        int bound = (int) Math.pow(10, length);
        return String.format(Locale.ROOT, "%0" + length + "d", RANDOM.nextInt(bound));
    }

    private String digest(String email, String code) {
        String pepper = properties.getCodePepper();
        if (pepper == null || pepper.isBlank()) throw new IllegalStateException("邮箱验证码摘要密钥未配置");
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(pepper.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal((email + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("无法生成邮箱验证码摘要", e);
        }
    }
}
