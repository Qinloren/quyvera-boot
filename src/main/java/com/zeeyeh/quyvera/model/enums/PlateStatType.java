package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 板块统计类型枚举
 * @author Qinloren
 * @date 2026/12/27 13:19
 */
@Getter
@AllArgsConstructor
public enum PlateStatType implements BaseEnum {
    VIEW(1, "view", "浏览量"),
    POST(2, "post", "帖子数"),
    TODAY_POST(3, "today_post", "今日帖子数"),
    MODERATOR(4, "moderator", "版主数"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
