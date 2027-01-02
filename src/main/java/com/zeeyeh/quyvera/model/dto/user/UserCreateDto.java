package com.zeeyeh.quyvera.model.dto.user;

import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.*;
import lombok.*;

import java.nio.charset.StandardCharsets;

/**
 * 用户创建请求参数
 * @author Qinloren
 * @date 2026/12/21 14:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = User.class)
public class UserCreateDto {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_-]{2,31}$", message = "用户名格式不正确")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String password;

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     *
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 状态
     */
    @NotNull(message = "用户状态不能为空")
    private UserStatus status;

    @AssertTrue(message = "密码不能超过72个字节大小")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
