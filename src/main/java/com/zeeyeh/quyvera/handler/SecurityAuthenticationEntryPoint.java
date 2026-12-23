package com.zeeyeh.quyvera.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/12/21 17:11
 */
@Component
@RequiredArgsConstructor
public class SecurityAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        boolean serviceUnavailable = exception instanceof AuthenticationServiceException;
        int status = serviceUnavailable ? HttpServletResponse.SC_SERVICE_UNAVAILABLE : HttpServletResponse.SC_UNAUTHORIZED;
        String message = serviceUnavailable ? "认证服务暂时不可用" : "未登录或登录会话已失效";
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        if (!serviceUnavailable) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }
        response.getWriter().write(
                jsonMapper.writeValueAsString(
                        Map.of(
                                "code", status,
                                "message", message
                        )
                )
        );
    }
}
