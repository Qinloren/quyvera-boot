package com.zeeyeh.quyvera.service;

/**
 * 登录保护 Service服务接口
 */
public interface LoginProtectionService {

    /**
     * 记录 IP 登录请求并检查是否超过限制。
     */
    void checkIp(String ip);

    boolean isCaptchaRequired(String ip);

    /**
     * 检查指定账号是否允许继续尝试登录。
     */
    void checkAccount(Long userId);

    /**
     * 记录账号密码认证失败。
     */
    void recordFailure(Long userId);

    /**
     * 清除账号认证失败记录。
     */
    void clearFailures(Long userId);
}