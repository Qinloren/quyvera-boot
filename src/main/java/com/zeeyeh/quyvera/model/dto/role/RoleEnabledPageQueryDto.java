package com.zeeyeh.quyvera.model.dto.role;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已启用角色分页查询请求参数
 * @author Qinloren
 * @date 2027/1/1 00:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleEnabledPageQueryDto {

    /**
     * 角色编码
     */
    @Size(max = 64, message = "角色编码不能超过64个字符")
    private String code;

    /**
     * 角色名称
     */
    @Size(max = 64, message = "角色名称不能超过64个字符")
    private String name;

    /**
     * 是否系统内置角色
     */
    private Boolean builtin;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(sortOrder|createTime|updateTime)$",
            message = "不支持的排序字段"
    )
    private String sort = "sortOrder";

    /**
     * 排序方向
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(
            regexp = "^(asc|desc)$",
            message = "不支持的排序方向"
    )
    private String order = "asc";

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