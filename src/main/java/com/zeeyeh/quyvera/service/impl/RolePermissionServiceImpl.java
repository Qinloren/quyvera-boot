package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.service.PermissionService;
import com.zeeyeh.quyvera.service.RolePermissionService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色权限关联表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-31 23:37:54
 */
@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl extends ServiceImpl<RolePermissionMapper, RolePermission> implements RolePermissionService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionService permissionService;
    private final UserService userService;
    private final Snowflake snowflake;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 查询角色拥有的权限
     * @param roleId 角色Id
     * @return 权限列表
     */
    @Override
    public List<PermissionVo> listRolePermissions(Long roleId) {
        BusinessAsserts.check(roleId == null, ErrorCode.ROLE_NOT_EXIST);
        Role role = roleMapper.selectById(roleId);
        BusinessAsserts.check(role == null, ErrorCode.ROLE_NOT_EXIST);
        List<Long> permissionIds = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().select(RolePermission::getPermissionId).eq(RolePermission::getRoleId, roleId).orderByAsc(RolePermission::getId)).stream()
                .map(RolePermission::getPermissionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return permissionService.listPermissions(permissionIds);
    }

    /**
     * 批量分配权限
     * 必须在事务中执行。
     * @param roleId 角色Id
     * @param permissionIds 权限Id集合
     * @param operatorId 操作者Id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, Collection<Long> permissionIds, Long operatorId) {
        Role role = requireRoleForUpdate(roleId);
        BusinessAsserts.check(role.getStatus() != RoleStatus.ACTIVE, ErrorCode.ROLE_PERMISSION_ROLE_DISABLED);
        List<Long> ids = normalizeIds(permissionIds);
        if (ids.isEmpty()) {
            return;
        }
        List<Permission> permissions = permissionMapper.selectList(new LambdaQueryWrapper<Permission>().in(Permission::getId, ids).orderByAsc(Permission::getId).last("FOR UPDATE"));
        BusinessAsserts.check(permissions.size() != ids.size(), ErrorCode.PERMISSION_NOT_EXIST);
        for (Permission permission : permissions) {
            BusinessAsserts.check(permission.getStatus() != PermissionStatus.ACTIVE, ErrorCode.ROLE_PERMISSION_PERMISSION_DISABLED);
        }
        Set<Long> existingIds = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>().select(RolePermission::getPermissionId).eq(RolePermission::getRoleId, roleId).in(RolePermission::getPermissionId, ids)).stream()
                .map(RolePermission::getPermissionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<Long> newPermissionIds = ids.stream()
                .filter(id -> !existingIds.contains(id))
                .toList();
        if (newPermissionIds.isEmpty()) {
            return;
        }
        OffsetDateTime now = OffsetDateTime.now();
        List<RolePermission> relations = newPermissionIds.stream()
                .map(permissionId -> {
                    RolePermission relation = new RolePermission();
                    relation.setId(snowflake.nextId());
                    relation.setRoleId(roleId);
                    relation.setPermissionId(permissionId);
                    relation.setCreateBy(operatorId);
                    relation.setCreateTime(now);
                    return relation;
                })
                .toList();
        try {
            BusinessAsserts.check(!this.saveBatch(relations), ErrorCode.ROLE_PERMISSION_ASSIGN_FAILED);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.ROLE_PERMISSION_ASSIGN_FAILED, e);
        }
        List<Long> userIds = listAffectedUserIds(roleId);
        invalidateUserSessions(userIds);
    }

    /**
     * 批量移除权限
     * 必须在事务中执行。
     * @param roleId 角色Id
     * @param permissionIds 权限Id集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePermissions(Long roleId, Collection<Long> permissionIds) {
        requireRoleForUpdate(roleId);
        List<Long> ids = normalizeIds(permissionIds);
        if (ids.isEmpty()) {
            return;
        }
        List<Long> existingIds = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().select(RolePermission::getPermissionId).eq(RolePermission::getRoleId, roleId).in(RolePermission::getPermissionId, ids)).stream()
                .map(RolePermission::getPermissionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (existingIds.isEmpty()) {
            return;
        }
        List<Long> userIds = listAffectedUserIds(roleId);
        int deletedCount = rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId).in(RolePermission::getPermissionId, existingIds));
        if (deletedCount > 0) {
            invalidateUserSessions(userIds);
        }
    }

    /**
     * 获取角色实体并锁定数据库记录
     * 必须在事务中调用。
     * @param roleId 角色Id
     * @return 角色实体
     */
    private Role requireRoleForUpdate(Long roleId) {
        BusinessAsserts.check(roleId == null, ErrorCode.ROLE_NOT_EXIST);
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getId, roleId).last("FOR UPDATE"));
        BusinessAsserts.check(role == null, ErrorCode.ROLE_NOT_EXIST);
        return role;
    }

    /**
     * 规范化Id集合
     * 过滤null、去重并升序排列。
     * @param ids 原始Id集合
     * @return 规范化后的Id集合
     */
    private List<Long> normalizeIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 查询拥有指定角色的全部用户Id
     * @param roleId 角色Id
     * @return 用户Id列表
     */
    private List<Long> listAffectedUserIds(Long roleId) {
        return userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getUserId).eq(UserRole::getRoleId, roleId)).stream()
                .map(UserRole::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 更新受影响用户的认证版本并发布安全信息变更事件
     * 必须在事务中调用。
     *
     * @param userIds 用户Id集合
     */
    private void invalidateUserSessions(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        List<Long> ids = userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        for (Long userId : ids) {
            boolean updated = userService.lambdaUpdate()
                    .setSql("auth_version = auth_version + 1")
                    .eq(User::getId, userId)
                    .update();
            // 用户不存在或已被逻辑删除时无需清理有效会话
            if (updated) {
                applicationEventPublisher.publishEvent(new UserSecurityChangedEvent(userId));
            }
        }
    }
}


