package com.zeeyeh.quyvera.model.dto.user;

import com.zeeyeh.quyvera.model.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户更新请求参数
 * @author Qinloren
 * @date 2026/12/21 14:36
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

    /**
     * 用户名
     */
    @Pattern(regexp ="^[a-zA-Z][a-zA-Z0-9_-]{2,31}$", message ="用户名格式不正确")
    private String username;

    /**
     * 手机号
     */
    @Pattern(regexp ="^1[3-9]\\d{9}$",message ="手机号格式不正确")
    private String phone;

    /**
     *
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 状态
     */
    private UserStatus status;
}
