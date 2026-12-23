package com.zeeyeh.quyvera.service;

public interface EmailCodeService {
    void sendRegistrationCode(String email, String captchaToken, String remoteIp);
    void verifyRegistrationCode(String email, String code);
}
