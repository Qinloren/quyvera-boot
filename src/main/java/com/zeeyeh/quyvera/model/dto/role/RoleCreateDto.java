package com.zeeyeh.quyvera.model.dto.role;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色创建请求参数
 * @author Qinloren
 * @date 2027/1/1 00:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleCreateDto {

    /**
     * 角色编码
     */
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "角色编码不能超过64个字符")
    @Pattern(
            regexp = "^[A-Z][A-Z0-9_]*$",
            message = "角色编码必须以大写字母开头，且只能包含大写字母、数字和下划线"
    )
    private String code;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64, message = "角色名称不能超过64个字符")
    private String name;

    /**
     * 角色描述
     */
    @Size(max = 512, message = "角色描述不能超过512个字符")
    private String description;

    /**
     * 排序编号
     */
    @Builder.Default
    @NotNull(message = "排序编号不能为空")
    @Min(value = 0, message = "排序编号不能小于0")
    private Integer sortOrder = 0;
}