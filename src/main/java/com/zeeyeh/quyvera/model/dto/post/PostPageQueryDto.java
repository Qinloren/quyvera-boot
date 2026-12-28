package com.zeeyeh.quyvera.model.dto.post;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子分页查询参数
 * @author Qinloren
 * @date 2026/12/26 13:57
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostPageQueryDto {

    /**
     * 作者Id
     */
    @Positive(message = "作者ID必须大于0")
    private Long userId;

    /**
     * 板块Id
     */
    @Positive(message = "板块ID必须大于0")
    private Long plateId;

    /**
     * 帖子标题
     */
    @Size(max = 200, message = "标题查询条件不能超过200个字符")
    private String title;

    /**
     * 帖子摘要
     */
    @Size(max = 500, message = "摘要查询条件不能超过500个字符")
    private String summary;

    /**
     * 帖子正文
     */
    @Size(max = 10000, message = "正文查询条件不能超过10000个字符")
    private String content;

    /**
     * 帖子类型Id
     */
    @Positive(message = "帖子类型ID必须大于0")
    private Long postTypeId;

    /**
     * 帖子状态
     */
    private PostStatus status;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 是否精华
     */
    private Boolean isEssence;

    /**
     * 是否锁定
     */
    private Boolean isLocked;

    /**
     * 创建时间
     */
    @Valid
    private TimeRangeDto createTimeRange;

    /**
     * 更新时间
     */
    @Valid
    private TimeRangeDto updateTimeRange;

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
