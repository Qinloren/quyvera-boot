package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 举报目标类型枚举
 * @author Qinloren
 * @date 2026/12/28 18:12
 */
@Getter
@AllArgsConstructor
public enum ReportTargetType implements BaseEnum {
    POST(0, "post", "帖子"),
    COMMENT(1, "comment", "评论"),
    USER(2, "user", "用户")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
