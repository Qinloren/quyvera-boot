package com.zeeyeh.quyvera.model.dto.permission;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权限更新请求参数
 * @author Qinloren
 * @date 2027/1/1 11:52
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionUpdateDto {

    /**
     * 权限名称
     */
    @Size(max = 64, message = "权限名称不能超过64个字符")
    @Pattern(
            regexp = "(?s).*\\S.*",
            message = "权限名称不能为空白字符串"
    )
    private String name;

    /**
     * 权限描述
     */
    @Size(max = 512, message = "权限描述不能超过512个字符")
    private String description;

    /**
     * 所属业务模块
     */
    @Size(max = 64, message = "所属业务模块不能超过64个字符")
    @Pattern(
            regexp = "(?s).*\\S.*",
            message = "所属业务模块不能为空白字符串"
    )
    private String module;

    /**
     * 排序编号
     */
    @Min(value = 0, message = "排序编号不能小于0")
    private Integer sortOrder;
}