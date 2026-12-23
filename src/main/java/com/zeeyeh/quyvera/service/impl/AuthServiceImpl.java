package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.model.dto.LoginDto;
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.service.AuthService;
import com.zeeyeh.quyvera.service.LoginProtectionService;
import com.zeeyeh.quyvera.service.LoginSessionService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.SecurityUtil;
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
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final LoginSessionService loginSessionService;
    private final LoginProtectionService loginProtectionService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserService userService, LoginSessionService loginSessionService, LoginProtectionService loginProtectionService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.loginSessionService = loginSessionService;
        this.loginProtectionService = loginProtectionService;
    }

    @Override
    public LoginVo login(LoginDto dto, String deviceName, String ip) {
        loginProtectionService.checkIp(ip);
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
    public void logout() {
        loginSessionService.revoke(SecurityUtil.getCurrentSessionId());
    }
}
