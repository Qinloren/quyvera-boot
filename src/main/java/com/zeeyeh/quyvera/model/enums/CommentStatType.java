package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 评论统计类型枚举
 * @author Qinloren
 * @date 2026/12/26 22:13
 */
@Getter
@AllArgsConstructor
public enum CommentStatType implements BaseEnum {
    LIKE(0, "like", "点赞"),
    FAVORITE(1, "favorite", "收藏"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
