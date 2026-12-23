package com.zeeyeh.quyvera.util;

import cn.hutool.core.util.StrUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;

/**
 * 安全工具类
 * @author Qinloren
 * @date 2026/12/21 17:00
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityUtil {

    public static OAuth2AuthenticatedPrincipal getPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof OAuth2AuthenticatedPrincipal principal)) {
            throw new AuthenticationCredentialsNotFoundException("用户未登录");
        }
        return principal;
    }

    public static Long getCurrentUserId() {
        String userId = getPrincipal().getAttribute("sub");
        if (StrUtil.isBlank(userId)) {
            return null;
        }
        return Long.valueOf(userId);
    }

    public static String getCurrentUsername() {
        return getPrincipal().getAttribute("username");
    }

    public static String getCurrentSessionId() {
        return getPrincipal().getAttribute("sessionId");
    }

    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof OAuth2AuthenticatedPrincipal;
    }
}
