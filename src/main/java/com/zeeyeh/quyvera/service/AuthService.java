package com.zeeyeh.quyvera.service;

import com.zeeyeh.quyvera.model.dto.auth.LoginDto;
import com.zeeyeh.quyvera.model.dto.user.UserRegisterDto;
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.model.vo.RegisterVo;

/**
 * 认证 Service服务接口
 * @author Qinloren
 * @date 2026/12/21 16:54
 */
public interface AuthService {

    /**
     * 登录
     * @param dto 登录请求参数
     * @param deviceName 设备名称
     * @param ip 请求ip
     * @return 登录结果
     */
    LoginVo login(LoginDto dto, String deviceName, String ip);

    /**
     * 注册
     * @param dto 注册请求参数
     * @param ip 请求ip
     * @return 注册结果
     */
    RegisterVo register(UserRegisterDto dto, String ip);

    /**
     * 退出登录
     */
    void logout();
}
