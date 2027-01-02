package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 举报响应对象
 * @author Qinloren
 * @date 2026/12/28 18:10
 */
@Data
public class ReportVo {

    /**
     * 举报记录ID
     */
    @JsonId
    private Long id;

    /**
     * 举报目标类型
     */
    private ReportTargetType targetType;

    /**
     * 被举报对象ID
     */
    @JsonId
    private Long targetId;

    /**
     * 举报原因类型
     */
    private ReportReasonType reasonType;

    /**
     * 举报补充说明
     */
    private String description;

    /**
     * 举报处理状态
     */
    private ReportStatus status;

    /**
     * 审核备注
     */
    private String handleRemark;

    /**
     * 审核时间
     */
    @JsonTimestamp
    private OffsetDateTime handledTime;

    /**
     * 举报时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}