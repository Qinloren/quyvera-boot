package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.RoleConvert;
import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.role.RoleCreateDto;
import com.zeeyeh.quyvera.model.dto.role.RoleEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RolePageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RoleUpdateDto;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.service.RoleService;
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
import java.util.*;

/**
 * 角色表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-31 23:37:54
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RoleConvert roleConvert;
    private final Snowflake snowflake;
    private final UserService userService;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 系统保留角色编码
     */
    private static final Set<String> RESERVED_CODES = Set.of(
            "SUPER_ADMIN",
            "ADMIN",
            "MODERATOR",
            "USER"
    );

    /**
     * 允许的排序字段
     */
    private final Map<String, SFunction<Role, ?>> sortFields = Map.of(
            "sortOrder", Role::getSortOrder,
            "createTime", Role::getCreateTime,
            "updateTime", Role::getUpdateTime
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVo createRole(RoleCreateDto dto) {
        BusinessAsserts.check(RESERVED_CODES.contains(dto.getCode()), ErrorCode.ROLE_CODE_RESERVED);
        BusinessAsserts.check(this.existByCode(dto.getCode()), ErrorCode.ROLE_CODE_ALREADY_EXIST);
        Role role = roleConvert.toEntity(dto);
        OffsetDateTime now = OffsetDateTime.now();
        role.setId(snowflake.nextId());
        role.setStatus(RoleStatus.ACTIVE);
        role.setBuiltin(false);
        role.setDeleted(false);
        role.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        role.setCreateTime(now);
        role.setUpdateTime(now);
        try {
            BusinessAsserts.check(!this.save(role), ErrorCode.ROLE_CREATE_FAILED);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.ROLE_CODE_ALREADY_EXIST, e);
        }

        return roleConvert.toVo(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVo updateRole(Long roleId, RoleUpdateDto dto) {
        Role role = requireRoleForUpdate(roleId);
        boolean isUpdateName = StrUtil.isNotBlank(dto.getName()) && !Objects.equals(role.getName(), dto.getName());
        boolean isUpdateDescription = dto.getDescription() != null && !Objects.equals(role.getDescription(), dto.getDescription());
        boolean isUpdateSortOrder = dto.getSortOrder() != null && !Objects.equals(role.getSortOrder(), dto.getSortOrder());
        if (!isUpdateName && !isUpdateDescription && !isUpdateSortOrder) {
            return roleConvert.toVo(role);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(isUpdateName, Role::getName, dto.getName())
                        .set(isUpdateDescription, Role::getDescription, dto.getDescription())
                        .set(isUpdateSortOrder, Role::getSortOrder, dto.getSortOrder())
                        .set(Role::getUpdateTime, OffsetDateTime.now())
                        .eq(Role::getId, roleId)
                        .update(), ErrorCode.ROLE_UPDATE_FAILED);
        return roleConvert.toVo(requireRole(roleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        Role role = requireRoleForUpdate(roleId);
        BusinessAsserts.check(Boolean.TRUE.equals(role.getBuiltin()), ErrorCode.ROLE_BUILTIN_CANNOT_DELETE);
        // 必须在删除用户角色关联之前获取受影响用户
        List<Long> userIds = listAffectedUserIds(roleId);
        // 删除角色权限关联
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        // 删除用户角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId));
        // 逻辑删除角色，同时维护更新时间
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(Role::getDeleted, true)
                        .set(Role::getUpdateTime, OffsetDateTime.now())
                        .eq(Role::getId, roleId)
                        .update(), ErrorCode.ROLE_DELETE_FAILED);
        // 更新受影响用户的认证版本
        invalidateUserSessions(userIds);
    }

    @Override
    public RoleVo getRole(Long roleId) {
        return roleConvert.toVo(requireRole(roleId));
    }

    @Override
    public RoleVo getRoleByCode(String code) {
        return roleConvert.toVo(requireRoleByCode(code));
    }

    @Override
    public Long requireRoleId(String code) {
        return requireRoleByCode(code).getId();
    }

    @Override
    public PageResult<RoleVo> pageQuery(RolePageQueryDto dto) {
        Page<Role> rolePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StrUtil.isNotBlank(dto.getCode()), Role::getCode, dto.getCode())
                .like(StrUtil.isNotBlank(dto.getName()), Role::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getDescription()), Role::getDescription, dto.getDescription())
                .eq(dto.getStatus() != null, Role::getStatus, dto.getStatus())
                .eq(dto.getBuiltin() != null, Role::getBuiltin, dto.getBuiltin());
        TimeRangeQuery.applyTimeRange(queryWrapper, Role::getCreateTime, dto.getCreateTime());
        TimeRangeQuery.applyTimeRange(queryWrapper, Role::getUpdateTime, dto.getUpdateTime());
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        // 第二排序条件，保证分页顺序稳定
        queryWrapper.orderByAsc(Role::getId);
        return buildPageResult(rolePage, queryWrapper);
    }

    @Override
    public PageResult<RoleVo> pageQueryEnabled(RoleEnabledPageQueryDto dto) {
        Page<Role> rolePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(Role::getStatus, RoleStatus.ACTIVE)
                .eq(StrUtil.isNotBlank(dto.getCode()), Role::getCode, dto.getCode())
                .like(StrUtil.isNotBlank(dto.getName()), Role::getName, dto.getName())
                .eq(dto.getBuiltin() != null, Role::getBuiltin, dto.getBuiltin());
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.orderByAsc(Role::getId);
        return buildPageResult(rolePage, queryWrapper);
    }

    @Override
    public List<RoleVo> listRoles(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> ids = roleIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        List<Role> roles = this.lambdaQuery()
                .in(Role::getId, ids)
                .orderByAsc(Role::getSortOrder)
                .orderByAsc(Role::getId)
                .list();
        return roleConvert.toVoList(roles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableRole(Long roleId) {
        updateRoleStatus(roleId, RoleStatus.ACTIVE, ErrorCode.ROLE_ENABLE_FAILED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableRole(Long roleId) {
        updateRoleStatus(roleId, RoleStatus.DISABLED, ErrorCode.ROLE_DISABLE_FAILED);
    }

    @Override
    public boolean existByCode(String code) {
        return StrUtil.isNotBlank(code) && this.lambdaQuery().eq(Role::getCode, code).exists();
    }

    @Override
    public boolean isRoleEnabled(Long roleId) {
        if (roleId == null) {
            return false;
        }
        return this.lambdaQuery()
                .eq(Role::getId, roleId)
                .eq(Role::getStatus, RoleStatus.ACTIVE)
                .exists();
    }

    /**
     * 根据角色Id获取角色实体
     * 角色不存在时抛出业务异常
     * @param roleId 角色Id
     * @return 角色实体
     */
    private Role requireRole(Long roleId) {
        BusinessAsserts.check(roleId == null, ErrorCode.ROLE_NOT_EXIST);
        Role role = this.getById(roleId);
        BusinessAsserts.check(role == null, ErrorCode.ROLE_NOT_EXIST);
        return role;
    }

    /**
     * 根据角色编码获取角色实体
     * @param code 角色编码
     * @return 角色实体
     */
    private Role requireRoleByCode(String code) {
        BusinessAsserts.check(StrUtil.isBlank(code), ErrorCode.ROLE_NOT_EXIST);
        Role role = this.lambdaQuery()
                .eq(Role::getCode, code)
                .one();
        BusinessAsserts.check(role == null, ErrorCode.ROLE_NOT_EXIST);
        return role;
    }

    /**
     * 获取角色实体并锁定数据库记录
     * 必须在事务中调用
     * @param roleId 角色Id
     * @return 角色实体
     */
    private Role requireRoleForUpdate(Long roleId) {
        BusinessAsserts.check(roleId == null, ErrorCode.ROLE_NOT_EXIST);
        Role role = this.lambdaQuery()
                .eq(Role::getId, roleId)
                .last("FOR UPDATE")
                .one();
        BusinessAsserts.check(role == null, ErrorCode.ROLE_NOT_EXIST);
        return role;
    }

    /**
     * 更新角色状态
     * 必须在事务中调用
     * @param roleId 角色Id
     * @param status 目标状态
     * @param errorCode 更新失败错误码
     */
    private void updateRoleStatus(Long roleId, RoleStatus status, ErrorCode errorCode) {
        Role role = requireRoleForUpdate(roleId);
        BusinessAsserts.check(status == RoleStatus.DISABLED && Boolean.TRUE.equals(role.getBuiltin()), ErrorCode.ROLE_BUILTIN_CANNOT_DISABLE);
        // 状态没有发生改变，不重复执行更新
        if (Objects.equals(role.getStatus(), status)) {
            return;
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                        .set(Role::getStatus, status)
                        .set(Role::getUpdateTime, OffsetDateTime.now())
                        .eq(Role::getId, roleId).update(), errorCode);
        invalidateUserSessions(listAffectedUserIds(roleId));
    }

    /**
     * 查询拥有指定角色的全部用户Id
     * @param roleId 角色Id
     * @return 用户Id列表
     */
    private List<Long> listAffectedUserIds(Long roleId) {
        return userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().select(UserRole::getUserId).eq(UserRole::getRoleId, roleId))
                .stream()
                .map(UserRole::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 更新受影响用户的认证版本并发布安全信息变更事件
     * 必须在事务中调用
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

    /**
     * 构建角色分页查询结果
     * @param rolePage 分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    private PageResult<RoleVo> buildPageResult(Page<Role> rolePage, LambdaQueryWrapper<Role> queryWrapper) {
        Page<Role> page = this.page(rolePage, queryWrapper);
        List<RoleVo> list = roleConvert.toVoList(page.getRecords());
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
}



