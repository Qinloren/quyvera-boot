package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限来源类型枚举
 * @author Qinloren
 * @date 2026/12/31 23:41
 */
@Getter
@AllArgsConstructor
public enum PermissionSourceType implements BaseEnum {
    SYSTEM(0, "system", "系统内置"),
    PLUGIN(1, "plugin", "插件注册"),
    CUSTOM(2, "custom", "自定义")
    ;
    private final Integer value;
    private final String data;
    private final String description;
}
