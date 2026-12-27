package com.zeeyeh.quyvera.model.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.ToString;

import java.nio.charset.StandardCharsets;

@Data
public class UserRegisterDto {
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_-]{2,31}$", message = "用户名格式不正确")
    private String username;

    @NotBlank
    @Size(min = 8, max = 72, message = "密码长度必须为 8-72 个字符")
    @ToString.Exclude
    private String password;

    @NotBlank @Email
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank
    @ToString.Exclude
    private String emailCode;

    @ToString.Exclude
    private String captchaToken;

    @AssertTrue(message = "密码不能超过72个字节")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
