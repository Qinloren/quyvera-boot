package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 点赞目标类型枚举
 * @author Qinloren
 * @date 2026/12/26 21:41
 */
@Getter
@AllArgsConstructor
public enum LikeTargetType implements BaseEnum {
    POST(0, "post", "帖子"),
    COMMENT(1, "comment", "comment"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
