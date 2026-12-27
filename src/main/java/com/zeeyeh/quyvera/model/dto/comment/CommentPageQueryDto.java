package com.zeeyeh.quyvera.model.dto.comment;

import com.zeeyeh.quyvera.model.enums.CommentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论分页查询参数
 * @author Qinloren
 * @date 2026/12/26 17:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentPageQueryDto {

    /**
     * 内容Id
     */
    private Long postId;

    /**
     * 评论者Id
     */
    private Long userId;

    /**
     * 父评论Id,0=顶级
     */
    private Long parentId;

    /**
     * 被回复用户Id
     */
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
}
