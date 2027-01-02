package com.zeeyeh.quyvera.handler;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.model.domain.Permission;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 系统内置权限初始化处理器
 * @author Qinloren
 * @date 2027/1/1 15:51
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class SystemPermissionInitializeRunnerHandler implements ApplicationRunner {

    private static final String SOURCE_ID = "quyvera-core";
    private final PermissionMapper permissionMapper;
    private final Snowflake snowflake;

    /**
     * 系统内置权限定义
     */
    private static final List<PermissionDefinition> PERMISSIONS = List.of(
            new PermissionDefinition("user:query", "查询用户", "用户管理", "user", 10),
            new PermissionDefinition("user:create", "创建用户", "用户管理", "user", 20),
            new PermissionDefinition("user:update", "修改用户", "用户管理", "user", 30),
            new PermissionDefinition("role:query", "查询角色", "角色管理", "role", 10),
            new PermissionDefinition("role:create", "创建角色", "角色管理", "role", 20),
            new PermissionDefinition("role:update", "修改角色", "角色管理", "role", 30),
            new PermissionDefinition("role:delete", "删除角色", "角色管理", "role", 40),
            new PermissionDefinition("permission:query", "查询权限", "权限管理", "permission", 10),
            new PermissionDefinition("permission:create", "创建权限", "权限管理", "permission", 20),
            new PermissionDefinition("permission:update", "修改权限", "权限管理", "permission", 30),
            new PermissionDefinition("permission:delete", "删除权限", "权限管理", "permission", 40),
            new PermissionDefinition("user:role:query", "查询用户角色", "用户角色管理", "user-role", 10),
            new PermissionDefinition("user:role:assign", "分配用户角色", "用户角色管理", "user-role", 20),
            new PermissionDefinition("role:permission:query", "查询角色权限", "角色权限管理", "role-permission", 10),
            new PermissionDefinition("role:permission:assign", "分配角色权限", "角色权限管理", "role-permission", 20),
            new PermissionDefinition("comment:pending:query", "查询待审核评论", "评论管理", "comment", 10),
            new PermissionDefinition("comment:audit", "审核评论", "评论管理", "comment", 20),
            new PermissionDefinition("report:admin:query", "查询全部举报", "举报管理", "report", 10),
            new PermissionDefinition("report:handle", "处理举报", "举报管理", "report", 20),
            new PermissionDefinition("post:status:update", "修改帖子状态", "帖子管理", "post", 10),
            new PermissionDefinition("post:flag:update", "修改帖子标记", "帖子管理", "post", 20),
            new PermissionDefinition("plate:create", "创建板块", "板块管理", "plate", 10),
            new PermissionDefinition("plate:update", "修改板块", "板块管理", "plate", 20),
            new PermissionDefinition("plate:delete", "删除板块", "板块管理", "plate", 30),
            new PermissionDefinition("post:type:query", "查询帖子类型", "帖子类型管理", "post-type", 10),
            new PermissionDefinition("post:type:create", "创建帖子类型", "帖子类型管理", "post-type", 20),
            new PermissionDefinition("post:type:update", "修改帖子类型", "帖子类型管理", "post-type", 30),
            new PermissionDefinition("post:type:delete", "删除帖子类型", "帖子类型管理", "post-type", 40),
            new PermissionDefinition("post:type:enable", "启用帖子类型", "帖子类型管理", "post-type", 50),
            new PermissionDefinition("post:type:disable", "禁用帖子类型", "帖子类型管理", "post-type", 60),
            new PermissionDefinition("announcement:query", "查询公告", "公告管理", "announcement", 10),
            new PermissionDefinition("announcement:create", "创建公告", "公告管理", "announcement", 20),
            new PermissionDefinition("announcement:update", "修改公告", "公告管理", "announcement", 30),
            new PermissionDefinition("announcement:delete", "删除公告", "公告管理", "announcement", 40),
            new PermissionDefinition("announcement:publish", "发布公告", "公告管理", "announcement", 50),
            new PermissionDefinition("announcement:withdraw", "撤回公告", "公告管理", "announcement", 60),
            new PermissionDefinition("announcement:top", "设置公告置顶", "公告管理", "announcement", 70),

// 插件生命周期管理
            new PermissionDefinition("plugin:query", "查询插件", "插件管理", "plugin", 10),
            new PermissionDefinition("plugin:install", "安装插件", "插件管理", "plugin", 20),
            new PermissionDefinition("plugin:uninstall", "卸载插件", "插件管理", "plugin", 30),
            new PermissionDefinition("plugin:enable", "启用插件", "插件管理", "plugin", 40),
            new PermissionDefinition("plugin:disable", "禁用插件", "插件管理", "plugin", 50),
            new PermissionDefinition("plugin:reload", "重载插件", "插件管理", "plugin", 60),
            new PermissionDefinition("plugin:synchronize", "同步插件状态", "插件管理", "plugin", 70),
            new PermissionDefinition("plugin:key:encryption:manage", "管理插件加密密钥", "插件安全管理", "plugin", 80),
            new PermissionDefinition("plugin:key:trust:manage", "管理插件可信公钥", "插件安全管理", "plugin", 90),
            new PermissionDefinition("plugin:config:query", "查询插件配置", "插件配置管理", "plugin", 100),
            new PermissionDefinition("plugin:config:update", "修改插件配置", "插件配置管理", "plugin", 110),
            new PermissionDefinition("plugin:config:reset", "重置插件配置", "插件配置管理", "plugin", 120),
            new PermissionDefinition("plugin:config:reload", "重载插件配置", "插件配置管理", "plugin", 130),
            new PermissionDefinition("plugin:log:query", "查询插件日志", "插件日志管理", "plugin", 140),
            new PermissionDefinition("plugin:log:queue:query", "查询插件日志队列状态", "插件日志管理", "plugin", 150),
            new PermissionDefinition("plugin:log:clean", "清理插件日志", "插件日志管理", "plugin", 160),
            new PermissionDefinition("dashboard:query", "查询工作台", "工作台", "dashboard", 10)
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        int inserted = 0;
        int updated = 0;
        for (PermissionDefinition definition : PERMISSIONS) {
            Permission permission = permissionMapper.selectOne(new LambdaQueryWrapper<Permission>().eq(Permission::getCode, definition.code())
            );
            if (permission == null) {
                permission = new Permission();
                OffsetDateTime now = OffsetDateTime.now();
                permission.setId(snowflake.nextId());
                permission.setCode(definition.code());
                permission.setName(definition.name());
                permission.setDescription(definition.description());
                permission.setModule(definition.module());
                permission.setSourceType(PermissionSourceType.SYSTEM);
                permission.setSourceId(SOURCE_ID);
                permission.setStatus(PermissionStatus.ACTIVE);
                permission.setSortOrder(definition.sortOrder());
                permission.setCreateTime(now);
                permission.setUpdateTime(now);
                permission.setDeleted(false);
                if (permissionMapper.insert(permission) != 1) {
                    throw new IllegalStateException("系统权限初始化失败：" + definition.code());
                }
                inserted++;
                continue;
            }
            if (permission.getSourceType() != PermissionSourceType.SYSTEM) {
                throw new IllegalStateException("系统权限编码发生来源冲突：" + definition.code());
            }
            boolean changed = !Objects.equals(permission.getName(), definition.name()) || !Objects.equals(permission.getDescription(), definition.description()) || !Objects.equals(permission.getModule(), definition.module()) || !Objects.equals(permission.getSortOrder(), definition.sortOrder());
            if (changed) {
                permission.setName(definition.name());
                permission.setDescription(definition.description());
                permission.setModule(definition.module());
                permission.setSortOrder(definition.sortOrder());
                permission.setUpdateTime(OffsetDateTime.now());
                if (permissionMapper.updateById(permission) != 1) {
                    throw new IllegalStateException("系统权限更新失败：" + definition.code());
                }
                updated++;
            }
        }
        log.info("系统权限初始化完成，共检查 {} 项，新增 {} 项，更新 {} 项", PERMISSIONS.size(), inserted, updated);
    }

    /**
     * 系统权限定义
     */
    private record PermissionDefinition(String code, String name, String description, String module, Integer sortOrder) {
    }
}