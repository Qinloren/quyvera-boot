package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.dto.role.RoleCreateDto;
import com.zeeyeh.quyvera.model.dto.role.RoleEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RolePageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RoleUpdateDto;
import com.zeeyeh.quyvera.model.vo.RoleVo;

import java.util.Collection;
import java.util.List;

/**
 * 角色表 Service服务接口
 * @author Qinloren
 * @date  2026-12-31 23:37:54
 */
public interface RoleService extends IService<Role> {

    /**
     * 创建角色
     * @param dto 角色创建参数
     * @return 创建后的角色信息
     */
    RoleVo createRole(RoleCreateDto dto);

    /**
     * 更新角色
     * @param roleId 角色Id
     * @param dto 角色更新参数
     * @return 更新后的角色信息
     */
    RoleVo updateRole(Long roleId, RoleUpdateDto dto);

    /**
     * 删除角色
     * @param roleId 角色Id
     */
    void deleteRole(Long roleId);

    /**
     * 根据角色Id获取角色信息
     * @param roleId 角色Id
     * @return 角色信息
     */
    RoleVo getRole(Long roleId);

    /**
     * 根据角色编码获取角色信息
     * @param code 角色编码
     * @return 角色信息
     */
    RoleVo getRoleByCode(String code);

    /**
     * 根据角色编码获取角色Id
     * 角色不存在时抛出业务异常
     * @param code 角色编码
     * @return 角色Id
     */
    Long requireRoleId(String code);

    /**
     * 分页查询角色列表
     * @param dto 分页查询参数
     * @return 角色分页结果
     */
    PageResult<RoleVo> pageQuery(RolePageQueryDto dto);

    /**
     * 分页查询已启用角色列表
     * @param dto 分页查询参数
     * @return 角色分页结果
     */
    PageResult<RoleVo> pageQueryEnabled(RoleEnabledPageQueryDto dto);

    /**
     * 批量获取角色信息
     * @param roleIds 角色Id集合
     * @return 角色信息列表
     */
    List<RoleVo> listRoles(Collection<Long> roleIds);

    /**
     * 启用角色
     * @param roleId 角色Id
     */
    void enableRole(Long roleId);

    /**
     * 禁用角色
     * @param roleId 角色Id
     */
    void disableRole(Long roleId);

    /**
     * 检查指定角色编码是否已经被占用
     * 包括已经被逻辑删除的角色
     * @param code 角色编码
     * @return 是否存在
     */
    boolean existByCode(String code);

    /**
     * 检查角色是否处于可用状态
     * @param roleId 角色Id
     * @return 是否可用
     */
    boolean isRoleEnabled(Long roleId);
}