package com.zeeyeh.quyvera.model.vo;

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
    private OffsetDateTime followTime;

    /**
     * 是否互相关注
     */
    private Boolean mutualFollowing;
}