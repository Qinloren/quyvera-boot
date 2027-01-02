package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.AnnouncementStatus;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 公告响应对象
 * @author Qinloren
 * @date 2026/12/28 12:28
 */
@Data
public class AnnouncementVo {

    /**
     * 公告Id
     */
    @JsonId
    private Long id;

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 状态
     */
    private AnnouncementStatus status;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 发布者Id
     */
    @JsonId
    private Long userId;

    /**
     * 发布时间
     */
    @JsonTimestamp
    private OffsetDateTime publishedTime;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @JsonTimestamp
    private OffsetDateTime updateTime;

    /**
     * 是否删除
     */
    private Boolean deleted;
}
