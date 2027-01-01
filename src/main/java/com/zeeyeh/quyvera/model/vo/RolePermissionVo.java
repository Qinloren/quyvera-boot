package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * @author Qinloren
 * @date 2026/12/31 23:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionVo {

    /**
     * 记录Id
     */
    private Long id;

    /**
     * 角色Id
     */
    private Long roleId;

    /**
     * 权限Id
     */
    private Long permissionId;

    /**
     * 分配者Id
     */
    private Long createBy;

    /**
     * 创建时间
     */
    private OffsetDateTime createTime;
}
