package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限状态枚举
 * @author Qinloren
 * @date 2026/12/31 23:41
 */
@Getter
@AllArgsConstructor
public enum PermissionStatus implements BaseEnum {
    ACTIVE(0, "active", "激活"),
    DISABLED(1, "disabled", "禁用")
    ;
    private final Integer value;
    private final String data;
    private final String description;
}
