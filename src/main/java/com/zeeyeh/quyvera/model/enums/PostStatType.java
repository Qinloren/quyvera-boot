package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子元数据类型枚举
 * @author Qinloren
 * @date 2026/12/26 14:04
 */
@Getter
@AllArgsConstructor
public enum PostStatType implements BaseEnum {
    VIEW(0, "view", "浏览"),
    LIKE(1, "like", "点赞"),
    COMMENT(2, "comment", "评论"),
    FAVORITE(3, "favorite", "收藏"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
