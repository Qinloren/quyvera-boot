package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 收藏响应对象
 * @author Qinloren
 * @date 2026/12/27 13:52
 */
@Data
public class FavoriteVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 收藏Id
     */
    @JsonId
    private Long id;

    /**
     * 收藏者Id
     */
    @JsonId
    private Long userId;

    /**
     * 目标类型
     */
    private FavoriteTargetType targetType;

    /**
     * 目标Id
     */
    @JsonId
    private Long targetId;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}
