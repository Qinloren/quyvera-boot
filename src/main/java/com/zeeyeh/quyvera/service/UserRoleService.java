package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.UserRole;
import com.zeeyeh.quyvera.model.vo.RoleVo;

import java.util.Collection;
import java.util.List;

/**
 * 用户角色关联表 Service服务接口
 * @author Qinloren
 * @date  2026-12-31 23:37:55
 */
public interface UserRoleService extends IService<UserRole> {

    /**
     * 查询用户拥有的角色
     * @param userId 用户Id
     * @return 角色列表
     */
    List<RoleVo> listUserRoles(Long userId);

    /**
     * 批量分配角色
     * @param userId 用户Id
     * @param roleIds 角色Id集合
     * @param operatorId 操作者Id
     */
    void assignRoles(Long userId, Collection<Long> roleIds, Long operatorId);

    /**
     * 批量移除角色
     * @param userId 用户Id
     * @param roleIds 角色Id集合
     */
    void removeRoles(Long userId, Collection<Long> roleIds);
}