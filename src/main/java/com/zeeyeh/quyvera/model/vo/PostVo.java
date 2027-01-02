package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 帖子响应对象
 * @author Qinloren
 * @date 2026/12/24 15:06
 */
@Data
public class PostVo {

    /**
     * 帖子Id
     */
    @JsonId
    private Long id;

    /**
     * 作者Id
     */
    @JsonId
    private Long userId;

    /**
     * 板块Id
     */
    @JsonId
    private Long plateId;

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子摘要
     */
    private String summary;

    /**
     * 帖子正文
     */
    private String content;

    /**
     * 帖子类型Id
     */
    @JsonId
    private Long postTypeId;

    /**
     * 帖子状态
     */
    private PostStatus status;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 是否精华
     */
    private Boolean isEssence;

    /**
     * 是否锁定
     */
    private Boolean isLocked;

    /**
     * 浏览数量
     */
    private Long viewCount;

    /**
     * 点赞数量
     */
    private Long likeCount;

    /**
     * 评论数量
     */
    private Long commentCount;

    /**
     * 收藏数量
     */
    private Long favoriteCount;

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
