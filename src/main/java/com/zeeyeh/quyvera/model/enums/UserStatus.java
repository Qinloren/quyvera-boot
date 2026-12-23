package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态枚举
 */
@Getter
@AllArgsConstructor
public enum UserStatus implements BaseEnum {
    NORMAL(0, "normal", "正常"),
    DISABLED(1, "disabled", "禁用"),
    BANNED(2, "banned", "封禁"),
    INACTIVE(3, "inactive", "未激活"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
