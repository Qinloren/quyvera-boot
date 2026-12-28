package com.zeeyeh.quyvera.model.dto.notification;

import com.zeeyeh.quyvera.model.enums.NotificationType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知分页查询参数
 * @author Qinloren
 * @date 2026/12/28 15:25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPageQueryDto {

    /**
     * 通知类型（可选）
     */
    private NotificationType type;

    /**
     * 是否已读（可选）
     * null：全部
     * true：已读
     * false：未读
     */
    private Boolean read;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(readTime|createTime)$",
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