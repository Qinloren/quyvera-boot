package com.zeeyeh.quyvera.model.dto.like;

import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批量查询点赞信息请求参数
 * @author Qinloren
 * @date 2026/12/26 22:34
 */
@Data
public class LikeBatchQueryDto {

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
     * 目标ID集合
     */
    @NotEmpty(message = "目标ID集合不能为空")
    @Size(max = 100, message = "一次最多查询100个目标")
    private List<
                @NotNull(message = "目标ID不能为空")
                @Positive(message = "目标ID必须大于0")
                        Long
                > targetIds;
}