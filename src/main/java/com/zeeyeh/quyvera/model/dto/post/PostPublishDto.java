package com.zeeyeh.quyvera.model.dto.post;

import com.zeeyeh.quyvera.model.domain.Post;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
    @NotNull(message = "作者ID不能为空")
    @Positive(message = "作者ID必须大于0")
    private Long userId;

    /**
     * 板块Id
     */
    @NotNull(message = "板块ID不能为空")
    @Positive(message = "板块ID必须大于0")
    private Long plateId;

    /**
     * 帖子标题
     */
    @NotBlank(message = "帖子标题不能为空")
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
    @NotBlank(message = "帖子正文不能为空")
    private String content;

    /**
     * 帖子类型Id
     */
    @NotNull(message = "帖子类型不能为空")
    @Positive(message = "帖子类型ID必须大于0")
    private Long postTypeId;
}
