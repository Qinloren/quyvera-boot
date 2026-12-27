package com.zeeyeh.quyvera.model.dto.post;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.domain.PostType;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子类型创建请求参数
 * @author Qinloren
 * @date 2026/12/26 12:39
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = PostType.class)
public class PostTypeCreateDto {

    /**
     * 类型编码
     */
    @NotBlank(message = "类型编码不能为空")
    @Size(max = 50, message = "类型编码不能超过50个字符")
    @Pattern(
            regexp = "^[a-z][a-z0-9_-]*$",
            message = "类型编码必须以小写字母开头，只能包含小写字母、数字、下划线和连字符"
    )
    private String code;

    /**
     * 类型名称
     */
    @NotBlank(message = "类型名称不能为空")
    @Size(max = 50, message = "类型名称不能超过50个字符")
    private String name;

    /**
     * 类型描述
     */
    @NotBlank(message = "类型描述不能为空")
    @Size(max = 255, message = "类型描述不能超过255个字符")
    private String description;

    /**
     * 详情页模板标识
     */
    @NotBlank(message = "详情页模板标识不能为空")
    @Size(max = 100, message = "模板标识不能超过100个字符")
    @Pattern(
            regexp = "^[a-zA-Z][a-zA-Z0-9_-]*$",
            message = "模板标识格式不正确"
    )
    private String templateKey;

    /**
     * 类型扩展配置
     */
    private JSONObject config;

    /**
     * 排序编号
     */
    @Min(value = 0, message = "排序编号不能小于0")
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;
}
