package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/12/28 15:14
 */
@Getter
@AllArgsConstructor
public enum NotificationType implements BaseEnum {
    COMMENT(1, "comment", "评论"),
    REPLY(2, "reply", "回复"),
    LIKE_POST(3, "like_post", "点赞"),
    LIKE_COMMENT(4, "like_comment", "点赞"),
    FOLLOW(5, "follow", "关注"),
    SYSTEM(6, "system", "系统")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
