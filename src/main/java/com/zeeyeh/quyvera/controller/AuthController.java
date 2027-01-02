package com.zeeyeh.quyvera.controller;

import cn.hutool.extra.servlet.JakartaServletUtil;
import com.zeeyeh.quyvera.model.dto.auth.EmailCodeRequestDto;
import com.zeeyeh.quyvera.model.dto.auth.LoginDto;
import com.zeeyeh.quyvera.model.dto.user.UserRegisterDto;
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.model.vo.RegisterVo;
import com.zeeyeh.quyvera.service.AuthService;
import com.zeeyeh.quyvera.service.EmailCodeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

/**
 * @author Qinloren
 * @date 2026/12/21 16:51
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailCodeService emailCodeService;

    @PostMapping("/login")
    public LoginVo login(@Valid @RequestBody LoginDto dto, HttpServletRequest request, HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        String clientIP = request.getRemoteAddr();
        String userAgent = JakartaServletUtil.getHeader(request, HttpHeaders.USER_AGENT, StandardCharsets.UTF_8);
        return authService.login(dto, userAgent, clientIP);
    }

    @PostMapping("/email/code")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendEmailCode(@Valid @RequestBody EmailCodeRequestDto dto, HttpServletRequest request) {
        emailCodeService.sendRegistrationCode(dto.getEmail(), dto.getCaptchaToken(), request.getRemoteAddr());
    }

    @PostMapping("/register")
    public RegisterVo register(@Valid @RequestBody UserRegisterDto dto, HttpServletRequest request, HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        return authService.register(dto, request.getRemoteAddr());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        authService.logout();
    }
}
