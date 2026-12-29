package com.zeeyeh.quyvera.model.dto.report;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员分页查询请求参数
 * @author Qinloren
 * @date 2026/12/28 18:50
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportAdminPageQueryDto {

    /**
     * 举报者ID
     */
    @Positive(message = "举报者ID必须大于0")
    private Long reporterId;

    /**
     * 举报目标类型
     */
    private ReportTargetType targetType;

    /**
     * 被举报对象ID
     */
    @Positive(message = "举报目标ID必须大于0")
    private Long targetId;

    /**
     * 举报原因类型
     */
    private ReportReasonType reasonType;

    /**
     * 举报处理状态
     */
    private ReportStatus status;

    /**
     * 审核管理员ID
     */
    @Positive(message = "审核管理员ID必须大于0")
    private Long handlerId;

    /**
     * 举报时间
     */
    @Valid
    private TimeRangeDto createTime;

    /**
     * 审核时间
     */
    @Valid
    private TimeRangeDto handledTime;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|handledTime)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 排序方向
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(regexp = "^(asc|desc)$", message = "不支持的排序方向")
    private String order = "desc";

    /**
     * 页码
     */
    @Builder.Default
    @Min(value = 1, message = "页码必须大于0")
    private long pageNumber = 1;

    /**
     * 每页大小
     */
    @Builder.Default
    @Min(value = 1, message = "每页大小至少为1")
    @Max(value = 100, message = "每页大小不能超过100")
    private long pageSize = 10;
}