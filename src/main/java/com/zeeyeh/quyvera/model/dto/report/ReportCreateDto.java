package com.zeeyeh.quyvera.model.dto.report;

import com.zeeyeh.quyvera.model.domain.Report;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 举报创建请求参数
 * @author Qinloren
 * @date 2026/12/28 18:45
 */
@Data
@AutoMapper(target = Report.class)
public class ReportCreateDto {

    /**
     * 举报目标类型
     */
    @NotNull(message = "举报目标类型不能为空")
    private ReportTargetType targetType;

    /**
     * 被举报对象ID
     */
    @NotNull(message = "举报目标ID不能为空")
    @Positive(message = "举报目标ID必须大于0")
    private Long targetId;

    /**
     * 举报原因类型
     */
    @NotNull(message = "举报原因不能为空")
    private ReportReasonType reasonType;

    /**
     * 举报补充说明
     */
    @Size(max = 500, message = "举报补充说明不能超过500个字符")
    private String description;
}