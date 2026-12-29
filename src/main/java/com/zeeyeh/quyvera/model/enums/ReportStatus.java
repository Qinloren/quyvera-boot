package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 举报状态枚举
 * @author Qinloren
 * @date 2026/12/28 18:12
 */
@Getter
@AllArgsConstructor
public enum ReportStatus implements BaseEnum {
    PENDING(0, "pending", "待处理"),
    ACCEPTED(1, "accepted", "举报成立"),
    REJECTED(2, "rejected", "举报不成立")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
