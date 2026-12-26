package com.zeeyeh.quyvera.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子搜索分页参数
 * @author Qinloren
 * @date 2026/12/26 14:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostSearchPageQueryDto {

    /**
     * 搜索key
     */
    private String key;

    /**
     * 帖子类型Id
     */
    private Long postTypeId;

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
