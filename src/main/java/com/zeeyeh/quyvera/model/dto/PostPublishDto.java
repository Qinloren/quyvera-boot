package com.zeeyeh.quyvera.model.dto;

import com.zeeyeh.quyvera.model.domain.Post;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子发布请求参数
 * @author Qinloren
 * @date 2026/12/26 13:42
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = Post.class)
public class PostPublishDto {

    /**
     * 作者Id
     */
    private Long userId;

    /**
     * 板块Id
     */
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
    private Long postTypeId;
}
