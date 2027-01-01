package com.zeeyeh.quyvera.model.dto.permission;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权限创建请求参数
 * @author Qinloren
 * @date 2027/1/1 11:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionCreateDto {

    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 128, message = "权限编码不能超过128个字符")
    private String code;

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 64, message = "权限名称不能超过64个字符")
    private String name;

    /**
     * 权限描述
     */
    @Size(max = 512, message = "权限描述不能超过512个字符")
    private String description;

    /**
     * 所属业务模块
     */
    @NotBlank(message = "所属业务模块不能为空")
    @Size(max = 64, message = "所属业务模块不能超过64个字符")
    private String module;

    /**
     * 排序编号
     */
    @Builder.Default
    @NotNull(message = "排序编号不能为空")
    @Min(value = 0, message = "排序编号不能小于0")
    private Integer sortOrder = 0;
}