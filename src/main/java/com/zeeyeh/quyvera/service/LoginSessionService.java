package com.zeeyeh.quyvera.service;

import com.zeeyeh.quyvera.model.domain.LoginSession;
import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.model.vo.LoginVo;

import java.util.List;

/**
 * 登录会话 service服务接口
 * @author Qinloren
 * @date 2026/12/21 16:22
 */
public interface LoginSessionService {

    /**
     * 创建会话
     * @param user 用户信息
     * @param deviceName 设备名称
     * @param ip 登录ip
     * @return 会话信息
     */
    LoginVo create(SecurityUser user, String deviceName, String ip);

    /**
     * 获取会话
     * @param token token
     * @return 会话信息
     */
    LoginSession findByToken(String token);

    /**
     * 获取会话
     * @param sessionId 会话Id
     * @return 会话信息
     */
    LoginSession findById(String sessionId);

    /**
     * 校验会话是否有效
     * @param sessionId 会话Id
     * @return 是否有效
     */
    boolean isActive(String sessionId);

    /**
     * 校验会话是否有效
      * @param session 会话
      * @return 是否有效
     */
    boolean isValid(LoginSession session);

    /**
     * 撤销会话
     * @param sessionId 会话Id
     */
    void revoke(String sessionId);

    /**
     * 查询用户所有有效会话
     * @param userId 用户Id
     * @return 用户所有有效会话
     */
    List<LoginSession> listByUserId(Long userId);

    /**
     * 撤销用户所有登录会话
     * @param userId 用户Id
     */
    void revokeAll(Long userId);
}
