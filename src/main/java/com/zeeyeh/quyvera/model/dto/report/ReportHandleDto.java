package com.zeeyeh.quyvera.model.dto.report;

import com.zeeyeh.quyvera.model.enums.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @author Qinloren
 * @date 2026/12/28 18:54
 */
@Data
public class ReportHandleDto {

    /**
     * 举报处理结果
     */
    @NotNull(message = "举报处理结果不能为空")
    private ReportStatus status;

    /**
     * 审核备注
     */
    @Size(max = 500, message = "审核备注不能超过500个字符")
    private String handleRemark;
}