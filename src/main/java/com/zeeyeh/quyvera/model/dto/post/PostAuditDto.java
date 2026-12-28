package com.zeeyeh.quyvera.model.dto.post;

import com.zeeyeh.quyvera.model.enums.PostStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 帖子审核请求参数
 * @author Qinloren
 * @date 2026/12/28 16:49
 */
@Data
public class PostAuditDto {

    /**
     * 帖子Id
     */
    @NotNull(message = "帖子Id不能为空")
    @Positive(message = "帖子Id必须大于0")
    private Long postId;

    /**
     * 审核状态
     * 只允许 PUBLISHED 或 REJECTED
     */
    @NotNull(message = "审核状态不能为空")
    private PostStatus status;
}