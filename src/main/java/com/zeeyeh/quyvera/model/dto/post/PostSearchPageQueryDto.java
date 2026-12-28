package com.zeeyeh.quyvera.model.dto.post;

import jakarta.validation.constraints.*;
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
    @NotBlank(message = "搜索关键词不能为空")
    @Size(max = 100, message = "搜索关键词不能超过100个字符")
    private String key;

    /**
     * 帖子类型Id
     */
    @Positive(message = "帖子类型ID必须大于0")
    private Long postTypeId;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(viewCount|likeCount|commentCount|favoriteCount|createTime|updateTime)$",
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
