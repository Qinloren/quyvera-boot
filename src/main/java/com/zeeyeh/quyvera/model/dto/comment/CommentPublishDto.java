package com.zeeyeh.quyvera.model.dto.comment;

import com.zeeyeh.quyvera.model.domain.Comment;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论发布请求参数
 * @author Qinloren
 * @date 2026/12/26 17:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = Comment.class)
public class CommentPublishDto {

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
     * 评论内容
     */
    private String content;
}
