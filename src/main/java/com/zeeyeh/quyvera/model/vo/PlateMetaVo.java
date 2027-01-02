package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 板块元数据响应对象
 * @author Qinloren
 * @date 2026/12/23 22:27
 */
@Data
public class PlateMetaVo {

    /**
     * 帖子数量
     */
    private Long postCount;

    /**
     * 今日发帖数
     */
    private Long todayPostCount;

    /**
     * 最后发帖时间
     */
    @JsonTimestamp
    private OffsetDateTime lastPostTime;

    /**
     * 最新帖子标题
     */
    private String lastPostTitle;

    /**
     * 累计浏览量
     */
    private Long viewCount;

    /**
     * 板块版主数
     */
    private Integer moderatorCount;
}
