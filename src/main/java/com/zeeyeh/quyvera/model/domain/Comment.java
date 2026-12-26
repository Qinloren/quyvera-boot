package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 评论表
 */
@TableName(value ="qy_comments")
@Data
public class Comment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 评论Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 内容Id
     */
    @TableField(value = "post_id")
    private Long postId;

    /**
     * 评论者Id
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 父评论Id,0=顶级
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 被回复用户Id
     */
    @TableField(value = "reply_user_id")
    private Long replyUserId;

    /**
     * 评论内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 评论状态
     */
    @TableField(value = "status")
    private CommentStatus status;

    /**
     * 点赞数
     */
    @TableField(value = "like_count")
    private Long likeCount;

    /**
     * 收藏数量
     */
    @TableField(value = "favorite_count")
    private Long favoriteCount;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private OffsetDateTime updateTime;

    /**
     * 是否删除
     */
    @TableField(value = "deleted")
    private Boolean deleted;
}