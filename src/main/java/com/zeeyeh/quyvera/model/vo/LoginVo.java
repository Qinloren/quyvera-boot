package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

/**
 * 登录响应对象
 * @author Qinloren
 * @date 2026/12/21 16:20
 */
@Data
@AllArgsConstructor
public class LoginVo {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 令牌类型
     */
    private String tokenType;

    /**
     * 有效期
     */
    private Instant expireAt;
}
