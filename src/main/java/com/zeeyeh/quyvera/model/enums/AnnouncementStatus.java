package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公告状态枚举
 * @author Qinloren
 * @date 2026/12/28 12:29
 */
@Getter
@AllArgsConstructor
public enum AnnouncementStatus implements BaseEnum {
    DRAFT(0, "draft", "草稿"),
    PUBLISHED(1, "published", "已发布"),
    WITHDRAWN(2, "withdrawn", "已撤回"),
    ;
    private final Integer value;
    private final String data;
    private final String description;
}
