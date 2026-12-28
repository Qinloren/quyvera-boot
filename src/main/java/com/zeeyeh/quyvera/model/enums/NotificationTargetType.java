package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/12/28 15:14
 */
@Getter
@AllArgsConstructor
public enum NotificationTargetType implements BaseEnum {
    POST(1, "post", "帖子"),
    COMMENT(2, "comment", "评论"),
    USER(3, "user", "用户"),
    ANNOUNCEMENT(4, "announcement", "公告")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
