package com.zeeyeh.quyvera.model.dto.permission;

import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已启用权限分页查询请求参数
 * @author Qinloren
 * @date 2027/1/1 11:53
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionEnabledPageQueryDto {

    /**
     * 权限编码
     */
    @Size(max = 128, message = "权限编码不能超过128个字符")
    private String code;

    /**
     * 权限名称
     */
    @Size(max = 64, message = "权限名称不能超过64个字符")
    private String name;

    /**
     * 所属业务模块
     */
    @Size(max = 64, message = "所属业务模块不能超过64个字符")
    private String module;

    /**
     * 权限来源类型
     */
    private PermissionSourceType sourceType;

    /**
     * 权限来源Id
     */
    @Size(max = 128, message = "权限来源Id不能超过128个字符")
    private String sourceId;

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