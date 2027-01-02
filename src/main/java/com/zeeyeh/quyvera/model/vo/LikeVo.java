package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 点赞响应对象
 * @author Qinloren
 * @date 2026/12/26 21:48
 */
@Data
public class LikeVo {

    /**
     * 点赞Id
     */
    @JsonId
    private Long id;

    /**
     * 点赞者Id
     */
    @JsonId
    private Long userId;

    /**
     * 目标类型
     */
    private LikeTargetType targetType;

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
