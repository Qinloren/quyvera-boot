package com.zeeyeh.quyvera.model.dto.post;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
    @Size(max = 50, message = "类型编码不能超过50个字符")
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
            regexp = "^(sortOrder|createTime|updateTime)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 排序方向
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(regexp = "^(asc|desc)$", message = "不支持的排序方向")
    private String order = "desc";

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
