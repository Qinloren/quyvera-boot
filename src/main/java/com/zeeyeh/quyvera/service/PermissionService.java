package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Permission;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionUpdateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.vo.PermissionVo;

import java.util.Collection;
import java.util.List;

/**
 * 权限表 Service服务接口
 * @author Qinloren
 * @date 2026-12-31 23:37:54
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 创建自定义权限
     * @param dto 权限创建参数
     * @return 创建后的权限信息
     */
    PermissionVo createPermission(PermissionCreateDto dto);

    /**
     * 修改权限
     * @param permissionId 权限Id
     * @param dto 权限修改参数
     * @return 修改后的权限信息
     */
    PermissionVo updatePermission(Long permissionId, PermissionUpdateDto dto);

    /**
     * 删除权限
     * @param permissionId 权限Id
     */
    void deletePermission(Long permissionId);

    /**
     * 启用权限
     * @param permissionId 权限Id
     */
    void enablePermission(Long permissionId);

    /**
     * 禁用权限
     * @param permissionId 权限Id
     */
    void disablePermission(Long permissionId);

    /**
     * 根据Id获取权限
     * @param permissionId 权限Id
     * @return 权限信息
     */
    PermissionVo getPermission(Long permissionId);

    /**
     * 根据权限编码获取权限
     * @param code 权限编码
     * @return 权限信息
     */
    PermissionVo getPermissionByCode(String code);

    /**
     * 判断权限编码是否存在
     * @param code 权限编码
     * @return 是否存在
     */
    boolean existByCode(String code);

    /**
     * 权限分页查询
     * @param dto 分页查询参数
     * @return 权限分页结果
     */
    PageResult<PermissionVo> pageQuery(PermissionPageQueryDto dto);

    /**
     * 查询已启用权限
     * @param dto 分页查询参数
     * @return 权限分页结果
     */
    PageResult<PermissionVo> pageQueryEnabled(PermissionEnabledPageQueryDto dto);

    /**
     * 批量查询权限
     * @param permissionIds 权限Id集合
     * @return 权限列表
     */
    List<PermissionVo> listPermissions(Collection<Long> permissionIds);

    /**
     * 根据权限编码获取权限Id
     * @param code 权限编码
     * @return 权限Id
     */
    Long requirePermissionId(String code);

    /**
     * 判断权限是否启用
     * @param permissionId 权限Id
     * @return 是否启用
     */
    boolean isPermissionEnabled(Long permissionId);

    /**
     * 根据权限来源查询权限
     * @param sourceType 来源类型
     * @param sourceId 来源Id
     * @return 权限列表
     */
    List<PermissionVo> listBySource(PermissionSourceType sourceType, String sourceId);

    /**
     * 查询用户拥有的所有已启用权限编码
     *
     * @param userId 用户Id
     * @return 权限编码集合
     */
    List<String> listEnabledPermissionCodesByUserId(Long userId);
}