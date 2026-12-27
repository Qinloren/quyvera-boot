package com.zeeyeh.quyvera.model.dto.favorite;

import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 批量查询用户对多个目标的收藏状态请求参数
 * @author Qinloren
 * @date 2026/12/27 14:36
 */
@Data
public class FavoriteBatchQueryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 收藏用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须大于0")
    private Long userId;

    /**
     * 收藏目标类型
     */
    @NotNull(message = "收藏目标类型不能为空")
    private FavoriteTargetType targetType;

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