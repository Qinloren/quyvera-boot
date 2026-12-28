package com.zeeyeh.quyvera.model.dto.announcement;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.AnnouncementStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公告分页查询参数
 * @author Qinloren
 * @date 2026/12/28 12:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementPageQueryDto {

    /**
     * 公告标题（模糊查询）
     */
    @Size(max = 200, message = "公告标题长度不能超过200个字符")
    private String title;

    /**
     * 公告状态
     */
    private AnnouncementStatus status;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 发布者用户ID
     */
    private Long userId;

    /**
     * 创建时间
     */
    private TimeRangeDto createTime;
    /**
     * 发布时间
     */
    private TimeRangeDto publishTime;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|publishedTime)$",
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
