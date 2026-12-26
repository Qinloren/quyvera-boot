package com.zeeyeh.quyvera.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

/**
 * 帖子类型分页查询请求参数
 * @author Qinloren
 * @date 2026/12/26 13:01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostTypePageQueryDto {

    /**
     * 类型编码
     */
    private String code;

    /**
     * 类型名称
     */
    private String name;

    /**
     * 类型描述
     */
    private String description;

    /**
     * 详情页模板标识
     */
    private String templateKey;

    /**
     * 类型扩展配置
     */
    private JsonNode config;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 创建时间
     */
    @Valid
    private TimeRangeDto createTime;

    /**
     * 创建时间
     */
    @Valid
    private TimeRangeDto updateTime;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|code|name|sortOrder|enabled|templateKey)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 页码
     */
    @Builder.Default
    @Min(value = 1, message = "页码必须大于0")
    private long pageNumber = 1;

    /**
     * 每页大小
     */
    @Builder.Default
    @Min(value = 1, message = "每页大小至少为1")
    @Max(value = 100, message = "每页大小不能超过100")
    private long pageSize = 10;
}
