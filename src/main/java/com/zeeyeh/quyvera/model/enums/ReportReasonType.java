package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 举报原因类型枚举
 * @author Qinloren
 * @date 2026/12/28 18:12
 */
@Getter
@AllArgsConstructor
public enum ReportReasonType implements BaseEnum {
    SPAN(0, "span", "垃圾广告"),
    ABUSE(1, "abuse", "辱骂攻击"),
    PRONOGRAPHY(2, "pronogtaphy", "色情低俗"),
    ILLEGAL(3, "illegal", "违法违规"),
    INFRINGEMENT(4, "infringement", "侵权抄袭"),
    OTHER(5, "other", "其他")
    ;

    private final Integer value;
    private final String data;
    private final String description;
}
