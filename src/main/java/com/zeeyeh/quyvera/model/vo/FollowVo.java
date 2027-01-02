package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 关注响应对象
 * @author Qinloren
 * @date 2026/12/27 14:33
 */
@Data
public class FollowVo implements Serializable {

    /**
     * 关注Id
     */
    @JsonId
    private Long id;

    /**
     * 关注者
     */
    @JsonId
    private Long userId;

    /**
     * 被关注者
     */
    @JsonId
    private Long followUserId;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}
