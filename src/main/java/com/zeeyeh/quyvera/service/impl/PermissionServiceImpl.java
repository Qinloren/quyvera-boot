package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.PermissionConvert;
import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionUpdateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.service.PermissionService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 权限表 Service接口实现
 * @author Qinloren
 * @date 2026-12-31 23:37:54
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl
        extends ServiceImpl<PermissionMapper, Permission>
        implements PermissionService {

    private final PermissionConvert permissionConvert;
    private final Snowflake snowflake;
    private final UserService userService;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 自定义权限来源Id
     */
    private static final String CUSTOM_SOURCE_ID = "custom";

    /**
     * 允许的排序字段
     */
    private final Map<String, SFunction<Permission, ?>> sortFields = Map.of(
            "sortOrder", Permission::getSortOrder,
            "createTime", Permission::getCreateTime,
            "updateTime", Permission::getUpdateTime
    );
    private final RoleMapper roleMapper;

    /**
     * 创建自定义权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PermissionVo createPermission(PermissionCreateDto dto) {
        BusinessAsserts.check(this.existByCode(dto.getCode()), ErrorCode.PERMISSION_CODE_ALREADY_EXIST);
        Permission permission = permissionConvert.toEntity(dto);
        OffsetDateTime now = OffsetDateTime.now();
        permission.setId(snowflake.nextId());
        permission.setSourceType(PermissionSourceType.CUSTOM);
        permission.setSourceId(CUSTOM_SOURCE_ID);
        permission.setStatus(PermissionStatus.ACTIVE);
        permission.setDeleted(false);
        permission.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        permission.setCreateTime(now);
        permission.setUpdateTime(now);
        try {
            BusinessAsserts.check(!this.save(permission), ErrorCode.PERMISSION_CREATE_FAILED);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.PERMISSION_CODE_ALREADY_EXIST, e);
        }
        return permissionConvert.toVo(permission);
    }
    /**
     * 修改权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PermissionVo updatePermission(Long permissionId, PermissionUpdateDto dto) {
        Permission permission = requireCustomPermissionForUpdate(permissionId);
        boolean isUpdateName = StrUtil.isNotBlank(dto.getName()) && !Objects.equals(permission.getName(), dto.getName());
        boolean isUpdateDescription = dto.getDescription() != null && !Objects.equals(permission.getDescription(), dto.getDescription());
        boolean isUpdateModule = StrUtil.isNotBlank(dto.getModule()) && !Objects.equals(permission.getModule(), dto.getModule());
        boolean isUpdateSortOrder = dto.getSortOrder() != null && !Objects.equals(permission.getSortOrder(), dto.getSortOrder());
        if (!isUpdateName && !isUpdateDescription && !isUpdateModule && !isUpdateSortOrder) {
            return permissionConvert.toVo(permission);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(isUpdateName, Permission::getName, dto.getName())
                        .set(isUpdateDescription, Permission::getDescription, dto.getDescription())
                        .set(isUpdateModule, Permission::getModule, dto.getModule())
                        .set(isUpdateSortOrder, Permission::getSortOrder, dto.getSortOrder())
                        .set(Permission::getUpdateTime, OffsetDateTime.now())
                        .eq(Permission::getId, permissionId)
                        .update(), ErrorCode.PERMISSION_UPDATE_FAILED);
        return permissionConvert.toVo(requirePermission(permissionId));
    }

    /**
     * 删除权限
     * 删除前获取受影响用户，清理角色权限关联，
     * 最后逻辑删除权限并更新受影响用户的认证版本。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long permissionId) {
        Permission permission = requireCustomPermissionForUpdate(permissionId);
        List<Long> userIds = listAffectedUserIds(permissionId);
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, permissionId));
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(Permission::getDeleted, true)
                        .set(Permission::getUpdateTime, OffsetDateTime.now())
                        .eq(Permission::getId, permissionId)
                        .update(), ErrorCode.PERMISSION_DELETE_FAILED);
        invalidateUserSessions(userIds);
    }

    /**
     * 根据Id获取权限
     */
    @Override
    public PermissionVo getPermission(Long permissionId) {
        return permissionConvert.toVo(requirePermission(permissionId));
    }

    /**
     * 根据权限编码获取权限
     */
    @Override
    public PermissionVo getPermissionByCode(String code) {
        return permissionConvert.toVo(requirePermissionByCode(code));
    }

    /**
     * 根据权限编码获取权限Id
     */
    @Override
    public Long requirePermissionId(String code) {
        return requirePermissionByCode(code).getId();
    }

    /**
     * 判断权限编码是否存在
     */
    @Override
    public boolean existByCode(String code) {
        return StrUtil.isNotBlank(code) && this.lambdaQuery().eq(Permission::getCode, code).exists();
    }

    /**
     * 判断权限是否启用
     */
    @Override
    public boolean isPermissionEnabled(Long permissionId) {
        if (permissionId == null) {
            return false;
        }
        return this.lambdaQuery()
                .eq(Permission::getId, permissionId)
                .eq(Permission::getStatus, PermissionStatus.ACTIVE)
                .exists();
    }

    /**
     * 批量查询权限
     */
    @Override
    public List<PermissionVo> listPermissions(Collection<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return List.of();
        }
        List<Long> ids = permissionIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        List<Permission> permissions = this.lambdaQuery()
                .in(Permission::getId, ids)
                .orderByAsc(Permission::getSortOrder)
                .orderByAsc(Permission::getId)
                .list();
        return permissionConvert.toVoList(permissions);
    }

    /**
     * 根据权限来源查询权限
     */
    @Override
    public List<PermissionVo> listBySource(PermissionSourceType sourceType, String sourceId) {

        if (sourceType == null || StrUtil.isBlank(sourceId)) {
            return List.of();
        }
        List<Permission> permissions = this.lambdaQuery()
                .eq(Permission::getSourceType, sourceType)
                .eq(Permission::getSourceId, sourceId)
                .orderByAsc(Permission::getSortOrder)
                .orderByAsc(Permission::getId)
                .list();
        return permissionConvert.toVoList(permissions);
    }

    /**
     * 权限分页查询
     */
    @Override
    public PageResult<PermissionVo> pageQuery(PermissionPageQueryDto dto) {
        Page<Permission> permissionPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StrUtil.isNotBlank(dto.getCode()), Permission::getCode, dto.getCode())
                .like(StrUtil.isNotBlank(dto.getName()), Permission::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getDescription()), Permission::getDescription, dto.getDescription())
                .eq(StrUtil.isNotBlank(dto.getModule()), Permission::getModule, dto.getModule())
                .eq(dto.getSourceType() != null, Permission::getSourceType, dto.getSourceType())
                .eq(StrUtil.isNotBlank(dto.getSourceId()), Permission::getSourceId, dto.getSourceId())
                .eq(dto.getStatus() != null, Permission::getStatus, dto.getStatus());
        TimeRangeQuery.applyTimeRange(queryWrapper, Permission::getCreateTime, dto.getCreateTime());
        TimeRangeQuery.applyTimeRange(queryWrapper, Permission::getUpdateTime, dto.getUpdateTime());
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        // 增加第二排序条件，保证分页顺序稳定
        queryWrapper.orderByAsc(Permission::getId);
        return buildPageResult(permissionPage, queryWrapper);
    }

    /**
     * 已启用权限分页查询
     */
    @Override
    public PageResult<PermissionVo> pageQueryEnabled(PermissionEnabledPageQueryDto dto) {
        Page<Permission> permissionPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getStatus, PermissionStatus.ACTIVE)
                .eq(StrUtil.isNotBlank(dto.getCode()), Permission::getCode, dto.getCode())
                .like(StrUtil.isNotBlank(dto.getName()), Permission::getName, dto.getName())
                .eq(StrUtil.isNotBlank(dto.getModule()), Permission::getModule, dto.getModule())
                .eq(dto.getSourceType() != null, Permission::getSourceType, dto.getSourceType())
                .eq(StrUtil.isNotBlank(dto.getSourceId()), Permission::getSourceId, dto.getSourceId());
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        // 保证分页顺序稳定
        queryWrapper.orderByAsc(Permission::getId);
        return buildPageResult(permissionPage, queryWrapper);
    }

    /**
     * 启用权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enablePermission(Long permissionId) {
        updatePermissionStatus(permissionId, PermissionStatus.ACTIVE, ErrorCode.PERMISSION_ENABLE_FAILED);
    }

    /**
     * 禁用权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disablePermission(Long permissionId) {
        updatePermissionStatus(permissionId, PermissionStatus.DISABLED, ErrorCode.PERMISSION_DISABLE_FAILED);
    }

    /**
     * 更新权限状态
     * 必须在事务中调用。
     */
    private void updatePermissionStatus(Long permissionId, PermissionStatus status, ErrorCode errorCode) {
        Permission permission = requireCustomPermissionForUpdate(permissionId);
        if (Objects.equals(permission.getStatus(), status)) {
            return;
        }
        List<Long> userIds = listAffectedUserIds(permissionId);
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(Permission::getStatus, status)
                        .set(Permission::getUpdateTime, OffsetDateTime.now())
                        .eq(Permission::getId, permissionId)
                        .update(), errorCode);
        invalidateUserSessions(userIds);
    }

    /**
     * 根据权限Id获取权限实体
     * 权限不存在时抛出业务异常。
     */
    private Permission requirePermission(Long permissionId) {
        BusinessAsserts.check(permissionId == null, ErrorCode.PERMISSION_NOT_EXIST);
        Permission permission = this.getById(permissionId);
        BusinessAsserts.check(permission == null, ErrorCode.PERMISSION_NOT_EXIST);
        return permission;
    }

    /**
     * 根据权限编码获取权限实体
     */
    private Permission requirePermissionByCode(String code) {
        BusinessAsserts.check(StrUtil.isBlank(code), ErrorCode.PERMISSION_NOT_EXIST);
        Permission permission = this.lambdaQuery()
                .eq(Permission::getCode, code)
                .one();
        BusinessAsserts.check(permission == null, ErrorCode.PERMISSION_NOT_EXIST);
        return permission;
    }

    /**
     * 获取权限实体并锁定数据库记录
     * 必须在事务中调用。
     */
    private Permission requirePermissionForUpdate(Long permissionId) {
        BusinessAsserts.check(permissionId == null, ErrorCode.PERMISSION_NOT_EXIST);
        Permission permission = this.lambdaQuery()
                .eq(Permission::getId, permissionId)
                .last("FOR UPDATE")
                .one();
        BusinessAsserts.check(permission == null, ErrorCode.PERMISSION_NOT_EXIST);
        return permission;
    }

    /**
     * 获取自定义权限并锁定数据库记录
     * SYSTEM 和 PLUGIN 权限不允许通过普通管理员接口修改。
     */
    private Permission requireCustomPermissionForUpdate(Long permissionId) {
        Permission permission = requirePermissionForUpdate(permissionId);
        BusinessAsserts.check(permission.getSourceType() != PermissionSourceType.CUSTOM, ErrorCode.PERMISSION_SOURCE_OPERATION_FORBIDDEN);
        return permission;
    }

    /**
     * 查询拥有指定权限的全部用户Id
     */
    private List<Long> listAffectedUserIds(Long permissionId) {
        List<Long> roleIds = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().select(RolePermission::getRoleId).eq(RolePermission::getPermissionId, permissionId))
                .stream()
                .map(RolePermission::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getUserId).in(UserRole::getRoleId, roleIds))
                .stream()
                .map(UserRole::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 更新受影响用户的认证版本并发布安全信息变更事件
     *
     * 必须在事务中调用。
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

    /**
     * 构建权限分页查询结果
     */
    private PageResult<PermissionVo> buildPageResult(Page<Permission> permissionPage, LambdaQueryWrapper<Permission> queryWrapper) {
        Page<Permission> page = this.page(permissionPage, queryWrapper);
        List<PermissionVo> list = permissionConvert.toVoList(page.getRecords());
        return new PageResult<>(
                list,
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent() == 1,
                page.getCurrent() >= page.getPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }

    /**
     * 查询用户拥有的所有已启用权限编码
     * 查询链路：
     * UserRole -> Role -> RolePermission -> Permission
     * @param userId 用户Id
     * @return 权限编码集合
     */
    @Override
    public List<String> listEnabledPermissionCodesByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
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
                .toList();
        if (activeRoleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permissionIds = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().select(RolePermission::getPermissionId).in(RolePermission::getRoleId, activeRoleIds)).stream()
                .map(RolePermission::getPermissionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return this.getBaseMapper().selectList(
                new LambdaQueryWrapper<Permission>().select(Permission::getCode)
                        .in(Permission::getId, permissionIds)
                        .eq(Permission::getStatus, PermissionStatus.ACTIVE)
                        .orderByAsc(Permission::getSortOrder)
                        .orderByAsc(Permission::getId)).stream()
                .map(Permission::getCode)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
    }
}