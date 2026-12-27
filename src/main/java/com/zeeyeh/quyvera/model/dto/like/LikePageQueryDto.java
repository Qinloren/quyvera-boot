package com.zeeyeh.quyvera.model.dto.like;

import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 点赞分页查询参数
 * @author Qinloren
 * @date 2026/12/26 21:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikePageQueryDto {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    private Long userId;

    /**
     * 点赞目标类型
     */
    @NotNull(message = "点赞目标类型不能为空")
    private LikeTargetType targetType;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|isTop|isEssence|isLocked|viewCount|likeCount|commentCount|favoriteCount)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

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
