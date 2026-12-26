package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子元数据标志类型枚举
 * @author Qinloren
 * @date 2026/12/26 14:10
 */
@Getter
@AllArgsConstructor
public enum PostMetaFlagType implements BaseEnum {
    TOP(0, "top", "置顶"),
    ESSENCE(1, "essence", "精华"),
    LOCKED(2, "locked", "锁定")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
