package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 关注用户响应对象
 * @author Qinloren
 * @date 2026/12/27 20:16
 */
@Data
public class FollowUserVo {

    /**
     * 用户信息
     */
    private UserVo user;

    /**
     * 关注时间
     */
    @JsonTimestamp
    private OffsetDateTime followTime;

    /**
     * 是否互相关注
     */
    private Boolean mutualFollowing;
}