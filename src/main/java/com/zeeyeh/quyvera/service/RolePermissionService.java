package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.RolePermission;
import com.zeeyeh.quyvera.model.vo.PermissionVo;

import java.util.Collection;
import java.util.List;

/**
 * 角色权限关联表 Service服务接口
 * @author Qinloren
 * @date  2026-12-31 23:37:55
 */
public interface RolePermissionService extends IService<RolePermission> {

    /**
     * 查询角色拥有的权限
     *
     * @param roleId 角色Id
     * @return 权限列表
     */
    List<PermissionVo> listRolePermissions(Long roleId);

    /**
     * 批量分配权限
     *
     * @param roleId 角色Id
     * @param permissionIds 权限Id集合
     * @param operatorId 操作者Id
     */
    void assignPermissions(
            Long roleId,
            Collection<Long> permissionIds,
            Long operatorId
    );

    /**
     * 批量移除权限
     *
     * @param roleId 角色Id
     * @param permissionIds 权限Id集合
     */
    void removePermissions(
            Long roleId,
            Collection<Long> permissionIds
    );
}