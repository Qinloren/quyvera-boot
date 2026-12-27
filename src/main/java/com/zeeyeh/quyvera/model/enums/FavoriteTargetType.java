package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收藏目标类型
 * @author Qinloren
 * @date 2026/12/27 13:50
 */
@Getter
@AllArgsConstructor
public enum FavoriteTargetType implements BaseEnum {
    COMMENT(0, "comment", "评论"),
    POST(1, "post", "帖子"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
