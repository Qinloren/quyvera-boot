package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 评论响应对象
 * @author Qinloren
 * @date 2026/12/26 17:30
 */
@Data
public class CommentVo {

    /**
     * 评论Id
     */
    @JsonId
    private Long id;

    /**
     * 内容Id
     */
    @JsonId
    private Long postId;

    /**
     * 评论者Id
     */
    @JsonId
    private Long userId;

    /**
     * 父评论Id,0=顶级
     */
    @JsonId
    private Long parentId;

    /**
     * 被回复用户Id
     */
    @JsonId
    private Long replyUserId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论状态
     */
    private CommentStatus status;

    /**
     * 点赞数
     */
    private Long likeCount;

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
}
