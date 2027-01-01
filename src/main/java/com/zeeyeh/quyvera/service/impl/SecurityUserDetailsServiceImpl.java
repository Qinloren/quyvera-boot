package com.zeeyeh.quyvera.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.service.SecurityUserDetailsService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.query.UserRefQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Spring Security 用户详情加载服务
 * @author Qinloren
 * @date 2026/12/21 16:34
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsServiceImpl implements SecurityUserDetailsService {

    private final UserService userService;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        UserRef ref;
        try {
            ref = UserRef.parse(identifier);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userService.getOne(UserRefQuery.build(ref));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        List<GrantedAuthority> authorities = loadAuthorities(user.getId());
        return new SecurityUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getStatus(),
                user.getAuthVersion(),
                authorities
        );
    }

    /**
     * 加载用户权限
     * 用户 -> 用户角色 -> 有效角色
     * -> 角色权限 -> 有效权限
     * SYSTEM、PLUGIN、CUSTOM 三种权限来源均支持。
     *
     * @param userId 用户Id
     * @return Spring Security 权限集合
     */
    private List<GrantedAuthority> loadAuthorities(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getRoleId).eq(UserRole::getUserId, userId)
                ).stream()
                .map(UserRole::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> activeRoleIds = roleMapper.selectList(
                new LambdaQueryWrapper<Role>().select(Role::getId).in(Role::getId, roleIds).eq(Role::getStatus, RoleStatus.ACTIVE)
                ).stream()
                .map(Role::getId)
                .filter(Objects::nonNull)
                .toList();
        if (activeRoleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permissionIds = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().select(RolePermission::getPermissionId).in(RolePermission::getRoleId, activeRoleIds)
                ).stream()
                .map(RolePermission::getPermissionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        List<Permission> permissions = permissionMapper.selectList(new LambdaQueryWrapper<Permission>().select(Permission::getCode).in(Permission::getId, permissionIds).eq(Permission::getStatus, PermissionStatus.ACTIVE));
        return permissions.stream()
                .map(Permission::getCode)
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .map(authority -> (GrantedAuthority) authority)
                .toList();
    }
}