package com.zeeyeh.quyvera.model.dto.role;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色更新请求参数
 * @author Qinloren
 * @date 2027/1/1 00:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdateDto {

    /**
     * 角色名称
     */
    @Size(max = 64, message = "角色名称不能超过64个字符")
    @Pattern(
            regexp = "(?s).*\\S.*",
            message = "角色名称不能为空白字符串"
    )
    private String name;

    /**
     * 角色描述
     */
    @Size(max = 512, message = "角色描述不能超过512个字符")
    private String description;

    /**
     * 排序编号
     */
    @Min(value = 0, message = "排序编号不能小于0")
    private Integer sortOrder;
}