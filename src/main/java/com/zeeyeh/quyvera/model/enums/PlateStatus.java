package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 板块状态枚举
 * @author Qinloren
 * @date 2026/12/23 22:15
 */
@Getter
@AllArgsConstructor
public enum PlateStatus implements BaseEnum {
    ACTIVE(0, "active", "正常"),
    DISABLED(1, "disabled", "禁用"),
    HIDDEN(2, "hidden", "隐藏"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
