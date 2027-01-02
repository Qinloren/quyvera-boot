package com.zeeyeh.quyvera.handler;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.model.domain.Permission;
import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.service.RolePermissionService;
import com.zeeyeh.quyvera.service.UserRoleService;
import com.zeeyeh.quyvera.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统内置角色初始化处理器
 * @author Qinloren
 * @date 2027/1/1 15:54
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class SystemRoleInitializeRunnerHandler implements ApplicationRunner {

    private static final String CORE_SOURCE_ID = "quyvera-core";

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleService userRoleService;
    private final RolePermissionService rolePermissionService;
    private final UserService userService;
    private final Snowflake snowflake;

    /**
     * 首次超级管理员用户名
     * 不配置则不自动绑定超级管理员。
     */
    @Value("${quyvera.security.bootstrap-super-admin-username:}")
    private String bootstrapSuperAdminUsername;

    /**
     * 内置角色定义
     */
    private static final List<RoleDefinition> ROLES = List.of(
            new RoleDefinition("SUPER_ADMIN", "超级管理员", "拥有系统全部权限", 10),
            new RoleDefinition("ADMIN", "管理员", "负责平台日常管理", 20),
            new RoleDefinition("MODERATOR", "内容管理员", "负责社区内容审核与治理", 30),
            new RoleDefinition("USER", "普通用户", "平台普通用户", 40)
    );

    /**
     * 管理员拥有的核心权限
     * 不授予用户角色分配和角色权限分配权限，
     * 避免普通管理员自行提升为超级管理员。
     */
    private static final List<String> ADMIN_PERMISSIONS = List.of(
            "user:query",
            "user:create",
            "user:update",
            "role:query",
            "role:create",
            "role:update",
            "role:delete",
            "permission:query",
            "permission:create",
            "permission:update",
            "permission:delete",
            "user:role:query",
            "role:permission:query",
            "comment:pending:query",
            "comment:audit",
            "report:admin:query",
            "report:handle",
            "post:status:update",
            "post:flag:update",
            "plate:create",
            "plate:update",
            "plate:delete",
            "post:type:query",
            "post:type:create",
            "post:type:update",
            "post:type:delete",
            "post:type:enable",
            "post:type:disable",
            "announcement:query",
            "announcement:create",
            "announcement:update",
            "announcement:delete",
            "announcement:publish",
            "announcement:withdraw",
            "announcement:top",
            "plugin:query",
            "plugin:install",
            "plugin:uninstall",
            "plugin:enable",
            "plugin:disable",
            "plugin:reload",
            "plugin:synchronize",
            "plugin:key:encryption:manage",
            "plugin:key:trust:manage",
            "plugin:config:query",
            "plugin:config:update",
            "plugin:config:reset",
            "plugin:config:reload",
            "plugin:log:query",
            "plugin:log:queue:query",
            "plugin:log:clean",
            "dashboard:query"
    );

    /**
     * 内容管理员权限
     */
    private static final List<String> MODERATOR_PERMISSIONS = List.of(
            "comment:pending:query",
            "comment:audit",
            "report:admin:query",
            "report:handle",
            "post:status:update",
            "post:flag:update"
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        Map<String, Role> roleMap = initializeRoles();
        User bootstrapAdmin = findBootstrapAdmin();
        Long operatorId = bootstrapAdmin == null ? null : bootstrapAdmin.getId();
        assignAllCorePermissions(roleMap.get("SUPER_ADMIN"), operatorId);
        assignPermissions(roleMap.get("ADMIN"), ADMIN_PERMISSIONS, operatorId);
        assignPermissions(roleMap.get("MODERATOR"), MODERATOR_PERMISSIONS, operatorId);
        if (bootstrapAdmin != null) {
            bindSuperAdmin(bootstrapAdmin, roleMap.get("SUPER_ADMIN"));
        }
        bindDefaultUserRoleToUnassignedUsers(roleMap.get("USER"));
        log.info("系统内置角色初始化完成，共初始化 {} 个角色", ROLES.size());
    }

    /**
     * 为没有任何角色的历史用户补齐默认 USER 角色
     * 已拥有其他角色的用户不会被修改。
     * @param userRole 普通用户角色
     */
    private void bindDefaultUserRoleToUnassignedUsers(Role userRole) {
        List<User> unassignedUsers = userService.lambdaQuery()
                .notExists("SELECT 1 FROM qy_user_roles ur " + "WHERE ur.user_id = qy_users.id")
                .list();
        for (User user : unassignedUsers) {
            userRoleService.assignRoles(user.getId(), List.of(userRole.getId()), null);
        }
        if (!unassignedUsers.isEmpty()) {
            log.info("已为 {} 个历史用户补齐默认 USER 角色", unassignedUsers.size());
        }
    }

    /**
     * 初始化内置角色
     */
    private Map<String, Role> initializeRoles() {
        Map<String, Role> roleMap = new HashMap<>();
        for (RoleDefinition definition : ROLES) {
            Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, definition.code()));
            OffsetDateTime now = OffsetDateTime.now();
            if (role == null) {
                role = new Role();
                role.setId(snowflake.nextId());
                role.setCode(definition.code());
                role.setName(definition.name());
                role.setDescription(definition.description());
                role.setStatus(RoleStatus.ACTIVE);
                role.setBuiltin(true);
                role.setSortOrder(definition.sortOrder());
                role.setCreateTime(now);
                role.setUpdateTime(now);
                role.setDeleted(false);
                if (roleMapper.insert(role) != 1) {
                    throw new IllegalStateException("内置角色创建失败：" + definition.code());
                }
            } else {
                if (!Boolean.TRUE.equals(role.getBuiltin())) {
                    throw new IllegalStateException("内置角色编码发生冲突：" + definition.code());
                }
                boolean changed = !Objects.equals(role.getName(), definition.name()) || !Objects.equals(role.getDescription(), definition.description()) || !Objects.equals(role.getSortOrder(), definition.sortOrder()) || !Objects.equals(role.getStatus(), RoleStatus.ACTIVE);
                if (changed) {
                    role.setName(definition.name());
                    role.setDescription(definition.description());
                    role.setSortOrder(definition.sortOrder());
                    role.setStatus(RoleStatus.ACTIVE);
                    role.setUpdateTime(now);
                    if (roleMapper.updateById(role) != 1) {
                        throw new IllegalStateException("内置角色更新失败：" + definition.code());
                    }
                }
            }
            roleMap.put(definition.code(), role);
        }
        return roleMap;
    }

    /**
     * 为超级管理员分配全部核心系统权限
     */
    private void assignAllCorePermissions(Role role, Long operatorId) {
        List<Long> permissionIds = permissionMapper.selectList(
                        new LambdaQueryWrapper<Permission>()
                                .select(Permission::getId)
                                .eq(Permission::getSourceType, PermissionSourceType.SYSTEM)
                                .eq(Permission::getSourceId, CORE_SOURCE_ID)
                                .eq(Permission::getStatus, PermissionStatus.ACTIVE)
                ).stream()
                .map(Permission::getId)
                .toList();
        if (permissionIds.isEmpty()) {
            throw new IllegalStateException("核心系统权限尚未初始化");
        }
        rolePermissionService.assignPermissions(role.getId(), permissionIds, operatorId);
    }

    /**
     * 为角色分配指定权限
     */
    private void assignPermissions(Role role, List<String> permissionCodes, Long operatorId) {
        List<Permission> permissions = permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>()
                        .in(Permission::getCode, permissionCodes)
                        .eq(Permission::getSourceType, PermissionSourceType.SYSTEM)
                        .eq(Permission::getSourceId, CORE_SOURCE_ID)
                        .eq(Permission::getStatus, PermissionStatus.ACTIVE));
        Set<String> existingCodes = permissions.stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        List<String> missingCodes = permissionCodes.stream()
                .filter(code -> !existingCodes.contains(code))
                .toList();
        if (!missingCodes.isEmpty()) {
            throw new IllegalStateException("系统权限尚未初始化或未启用：" + missingCodes);
        }
        List<Long> permissionIds = permissions.stream()
                .map(Permission::getId)
                .toList();
        // 复用已有角色权限服务，保证重复执行不会重复插入
        rolePermissionService.assignPermissions(role.getId(), permissionIds, operatorId);
    }

    /**
     * 获取首次超级管理员用户
     */
    private User findBootstrapAdmin() {
        if (StrUtil.isBlank(bootstrapSuperAdminUsername)) {
            log.warn("未配置首次超级管理员用户名，跳过超级管理员用户绑定");
            return null;
        }
        User user = userService.lambdaQuery().eq(User::getUsername, bootstrapSuperAdminUsername.trim()).one();
        if (user == null) {
            throw new IllegalStateException("首次超级管理员用户不存在：" + bootstrapSuperAdminUsername);
        }
        return user;
    }

    /**
     * 为指定用户绑定超级管理员角色
     * @param user 用户
     * @param role 超级管理员角色
     */
    private void bindSuperAdmin(User user, Role role) {
        userRoleService.assignRoles(
                user.getId(),
                List.of(role.getId()),
                null
        );

        log.info("已确保用户 {} 拥有超级管理员角色", user.getUsername());
    }

    /**
     * 内置角色定义
     */
    private record RoleDefinition(String code, String name, String description, Integer sortOrder) {
    }
}