package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子状态枚举
 * @author Qinloren
 * @date 2026/12/24 15:10
 */
@Getter
@AllArgsConstructor
public enum PostStatus implements BaseEnum {
    PENDING(0, "pending", "待审核"),
    PUBLISHED(1, "published", "已发布"),
    REJECTED(2, "rejected", "已拒绝"),
    HIDDEN(3, "hidden", "已隐藏"),
    DRAFT(4, "draft", "草稿"),
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
