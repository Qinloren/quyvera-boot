package com.zeeyeh.quyvera.model.dto.comment;

import com.zeeyeh.quyvera.model.enums.CommentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审核评论请求参数
 * @author Qinloren
 * @date 2026/12/26 17:56
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentAuditDto {
    /**
     * 评论 ID
     */
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    /**
     * 审核结果
     */
    @NotNull(message = "审核状态不能为空")
    private CommentStatus status;
}
