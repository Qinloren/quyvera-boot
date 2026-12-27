package com.zeeyeh.quyvera.model.dto.post;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.domain.PostType;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子类型更新请求参数
 * @author Qinloren
 * @date 2026/12/26 12:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = PostType.class)
public class PostTypeUpdateDto {

    /**
     * 类型编码
     */
    private String code;

    /**
     * 类型名称
     */
    @Size(max = 50, message = "类型名称不能超过50个字符")
    private String name;

    /**
     * 类型描述
     */
    @Size(max = 255, message = "类型描述不能超过255个字符")
    private String description;

    /**
     * 详情页模板标识
     */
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
