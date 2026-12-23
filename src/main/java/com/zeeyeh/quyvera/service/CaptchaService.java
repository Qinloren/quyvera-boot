package com.zeeyeh.quyvera.service;

public interface CaptchaService {
    void verify(String token, String remoteIp);
}
