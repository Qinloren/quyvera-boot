package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 收藏表
 */
@TableName(value ="qy_favorites")
@Data
public class Favorite implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 收藏Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 收藏者Id
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 目标类型
     */
    @TableField(value = "target_type")
    private FavoriteTargetType targetType;

    /**
     * 目标Id
     */
    @TableField(value = "target_id")
    private Long targetId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;
}