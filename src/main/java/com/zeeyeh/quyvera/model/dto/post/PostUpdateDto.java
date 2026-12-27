package com.zeeyeh.quyvera.model.dto.post;

import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子更新请求参数
 * @author Qinloren
 * @date 2026/12/26 13:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = Post.class)
public class PostUpdateDto {

    /**
     * 作者Id
     */
    private Long userId;

    /**
     * 板块Id
     */
    @Positive(message = "板块ID必须大于0")
    private Long plateId;

    /**
     * 帖子标题
     */
    @Size(max = 200, message = "帖子标题不能超过200个字符")
    private String title;

    /**
     * 帖子摘要
     */
    @Size(max = 500, message = "帖子摘要不能超过500个字符")
    private String summary;

    /**
     * 帖子正文
     */
    private String content;

    /**
     * 帖子类型Id
     */
    @Positive(message = "帖子类型ID必须大于0")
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
}
