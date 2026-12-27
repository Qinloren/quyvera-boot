package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.convert.UserConvert;
import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.model.dto.auth.LoginDto;
import com.zeeyeh.quyvera.model.dto.auth.UserRegisterDto;
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.model.vo.RegisterVo;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.*;
import com.zeeyeh.quyvera.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * 认证 Service服务接口
 * @author Qinloren
 * @date 2026/12/21 16:55
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final LoginSessionService loginSessionService;
    private final LoginProtectionService loginProtectionService;
    private final CaptchaService captchaService;
    private final EmailCodeService emailCodeService;
    private final RegistrationProtectionService registrationProtectionService;
    private final UserConvert userConvert;

    @Override
    public LoginVo login(LoginDto dto, String deviceName, String ip) {
        loginProtectionService.checkIp(ip);
        if (loginProtectionService.isCaptchaRequired(ip)) {
            captchaService.verify(dto.getCaptchaToken(), ip);
        }
        Authentication authenticate = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                dto.getUser().value(),
                dto.getPassword()
        ));
        if (!((authenticate.getPrincipal()) instanceof SecurityUser securityUser)) {
            throw new AuthenticationServiceException("认证主体类型异常");
        }
        Long userId = securityUser.getId();
        if (userId == null) {
            throw new AuthenticationServiceException("认证主题缺少用户标识");
        }
        loginProtectionService.clearFailures(userId);
        userService.updateLastLogin(userId, ip);
        return loginSessionService.create(securityUser, deviceName, ip);
    }

    @Override
    public RegisterVo register(UserRegisterDto dto, String ip) {
        registrationProtectionService.checkIp(ip);
        captchaService.verify(dto.getCaptchaToken(), ip);
        emailCodeService.verifyRegistrationCode(dto.getEmail(), dto.getEmailCode());
        UserVo user = userService.registerUser(dto, ip);
        return userConvert.toRegisterVo(user);
    }

    @Override
    public void logout() {
        loginSessionService.revoke(SecurityUtil.getCurrentSessionId());
    }
}
