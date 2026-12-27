package com.zeeyeh.quyvera.model.dto.like;

import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 查询点赞状态请求参数
 * @author Qinloren
 * @date 2026/12/26 22:34
 */
@Data
public class LikeStatusQueryDto {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须大于0")
    private Long userId;

    /**
     * 目标类型
     */
    @NotNull(message = "点赞目标类型不能为空")
    private LikeTargetType targetType;

    /**
     * 目标ID
     */
    @NotNull(message = "目标ID不能为空")
    @Positive(message = "目标ID必须大于0")
    private Long targetId;
}