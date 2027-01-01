package com.zeeyeh.quyvera.model.dto.relation;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 角色权限批量操作请求参数
 * @author Qinloren
 * @date 2027/1/1 15:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionBatchDto {

    /**
     * 权限Id集合
     */
    @NotEmpty(message = "权限Id集合不能为空")
    private List<@NotNull(message = "权限Id不能为空") @Positive(message = "权限Id必须大于0") Long> permissionIds;
}
