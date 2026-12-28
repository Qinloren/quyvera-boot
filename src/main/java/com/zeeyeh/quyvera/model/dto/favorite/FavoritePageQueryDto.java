package com.zeeyeh.quyvera.model.dto.favorite;

import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Qinloren
 * @date 2026/12/27 13:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoritePageQueryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 收藏目标类型
     */
    private FavoriteTargetType targetType;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime)$",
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