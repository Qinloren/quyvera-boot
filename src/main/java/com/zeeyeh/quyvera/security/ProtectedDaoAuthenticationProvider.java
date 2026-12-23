package com.zeeyeh.quyvera.security;

import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.service.LoginProtectionService;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * @author Qinloren
 * @date 2026/12/22 15:16
 */
public class ProtectedDaoAuthenticationProvider extends DaoAuthenticationProvider {

    private final LoginProtectionService loginProtectionService;

    public ProtectedDaoAuthenticationProvider(
            UserDetailsService userDetailsService,
            LoginProtectionService loginProtectionService
    ) {
        super(userDetailsService);

        this.loginProtectionService = loginProtectionService;
    }

    @Override
    protected void additionalAuthenticationChecks(
            UserDetails userDetails,
            UsernamePasswordAuthenticationToken authentication
    ) {
        if (!(userDetails instanceof SecurityUser securityUser)) {
            throw new AuthenticationServiceException(
                    "认证主体类型异常"
            );
        }

        Long userId = securityUser.getId();

        if (userId == null) {
            throw new AuthenticationServiceException(
                    "认证主体缺少用户标识"
            );
        }

        // BCrypt 密码验证前检查账号是否受到限制。
        loginProtectionService.checkAccount(userId);

        try {
            // 保留 Spring Security 原有的密码验证机制。
            super.additionalAuthenticationChecks(
                    userDetails,
                    authentication
            );
        } catch (BadCredentialsException e) {
            // 仅密码凭据错误时增加账号失败次数。
            loginProtectionService.recordFailure(userId);

            throw e;
        }
    }
}