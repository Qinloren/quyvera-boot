package com.zeeyeh.quyvera.model.dto.auth;

import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

import java.nio.charset.StandardCharsets;

/**
 * 登录请求参数
 * @author Qinloren
 * @date 2026/12/21 16:53
 */
@Data
public class LoginDto {

    /**
     * 用户标识
     */
    @NotNull(message = "用户标识不能为空")
    private UserRef user;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @ToString.Exclude
    @Size(max = 72, message = "密码长度超出限制")
    private String password;

    @ToString.Exclude
    private String captchaToken;

    @AssertTrue(message = "密码不能超过72个字节大小")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
