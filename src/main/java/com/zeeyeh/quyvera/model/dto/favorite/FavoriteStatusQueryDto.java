package com.zeeyeh.quyvera.model.dto.favorite;

import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 查询收藏状态
 * @author Qinloren
 * @date 2026/12/27 14:37
 */
@Data
public class FavoriteStatusQueryDto implements Serializable {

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
     * 收藏目标ID
     */
    @NotNull(message = "收藏目标ID不能为空")
    @Positive(message = "收藏目标ID必须大于0")
    private Long targetId;
}