package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.UserRole;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.service.RoleService;
import com.zeeyeh.quyvera.service.UserRoleService;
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
 * 用户角色关联表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-31 23:37:55
 */
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final UserService userService;
    private final RoleService roleService;
    private final Snowflake snowflake;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 查询用户拥有的角色
     * @param userId 用户Id
     * @return 角色列表
     */
    @Override
    public List<RoleVo> listUserRoles(Long userId) {
        requireUser(userId);
        List<Long> roleIds = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getRoleId).eq(UserRole::getUserId, userId).orderByAsc(UserRole::getId)).stream()
                .map(UserRole::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return roleService.listRoles(roleIds);
    }

    /**
     * 批量分配角色
     * @param userId 用户Id
     * @param roleIds 角色Id集合
     * @param operatorId 操作者Id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, Collection<Long> roleIds, Long operatorId) {
        BusinessAsserts.check(userId == null, ErrorCode.USER_NOT_EXIST);
        List<Long> ids = normalizeIds(roleIds);
        List<Role> roles = ids.isEmpty() ? List.of() : lockRoles(ids);
        BusinessAsserts.check(roles.size() != ids.size(), ErrorCode.ROLE_NOT_EXIST);
        for (Role role : roles) {
            BusinessAsserts.check(role.getStatus() != RoleStatus.ACTIVE, ErrorCode.USER_ROLE_ROLE_DISABLED);
        }
        requireUserForUpdate(userId);
        if (ids.isEmpty()) {
            return;
        }
        Set<Long> existingIds = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getRoleId).eq(UserRole::getUserId, userId).in(UserRole::getRoleId, ids)).stream()
                .map(UserRole::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<Long> newRoleIds = ids.stream().filter(id -> !existingIds.contains(id)).toList();
        if (newRoleIds.isEmpty()) {
            return;
        }
        OffsetDateTime now = OffsetDateTime.now();
        List<UserRole> relations = newRoleIds.stream()
                .map(roleId -> {
                    UserRole relation = new UserRole();
                    relation.setId(snowflake.nextId());
                    relation.setUserId(userId);
                    relation.setRoleId(roleId);
                    relation.setCreateBy(operatorId);
                    relation.setCreateTime(now);
                    return relation;
                })
                .toList();
        try {
            BusinessAsserts.check(!this.saveBatch(relations), ErrorCode.USER_ROLE_ASSIGN_FAILED);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.USER_ROLE_ASSIGN_FAILED, e);
        }
        invalidateUserSession(userId);
    }

    /**
     * 批量移除角色
     * @param userId 用户Id
     * @param roleIds 角色Id集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRoles(Long userId, Collection<Long> roleIds) {
        BusinessAsserts.check(userId == null, ErrorCode.USER_NOT_EXIST);
        List<Long> ids = normalizeIds(roleIds);
        if (!ids.isEmpty()) {
            lockRoles(ids);
        }
        requireUserForUpdate(userId);
        if (ids.isEmpty()) {
            return;
        }
        List<Long> existingIds = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getRoleId).eq(UserRole::getUserId, userId).in(UserRole::getRoleId, ids)).stream()
                .map(UserRole::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (existingIds.isEmpty()) {
            return;
        }
        int deletedCount = userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId).in(UserRole::getRoleId, existingIds));
        if (deletedCount > 0) {
            invalidateUserSession(userId);
        }
    }

    /**
     * 根据角色Id集合锁定角色记录
     * @param roleIds 角色Id集合
     * @return 角色列表
     */
    private List<Role> lockRoles(Collection<Long> roleIds) {
        return roleMapper.selectList(
                new LambdaQueryWrapper<Role>()
                        .in(Role::getId, roleIds)
                        .orderByAsc(Role::getId)
                        .last("FOR UPDATE")
        );
    }

    /**
     * 获取用户实体
     * @param userId 用户Id
     * @return 用户实体
     */
    private User requireUser(Long userId) {
        BusinessAsserts.check(userId == null, ErrorCode.USER_NOT_EXIST);
        User user = userService.getById(userId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        return user;
    }

    /**
     * 获取用户实体并锁定数据库记录
     * @param userId 用户Id
     * @return 用户实体
     */
    private User requireUserForUpdate(Long userId) {
        BusinessAsserts.check(userId == null, ErrorCode.USER_NOT_EXIST);
        User user = userService.lambdaQuery()
                .eq(User::getId, userId)
                .last("FOR UPDATE")
                .one();
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        return user;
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
     * 更新用户认证版本并发布安全信息变更事件
     * @param userId 用户Id
     */
    private void invalidateUserSession(Long userId) {
        boolean updated = userService.lambdaUpdate()
                .setSql("auth_version = auth_version + 1")
                .eq(User::getId, userId)
                .update();
        if (updated) {
            applicationEventPublisher.publishEvent(new UserSecurityChangedEvent(userId));
        }
    }
}


