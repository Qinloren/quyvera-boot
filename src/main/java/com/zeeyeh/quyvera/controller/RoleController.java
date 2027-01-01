package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.role.RoleCreateDto;
import com.zeeyeh.quyvera.model.dto.role.RoleEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RolePageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RoleUpdateDto;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 角色表 Controller接口
 * @author Qinloren
 * @date 2027/1/1 00:50
 */
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
     * 分页查询角色
     * @param dto 分页查询参数
     * @return 角色分页结果
     */
    @PreAuthorize("hasAuthority('role:query')")
    @GetMapping
    public PageResult<RoleVo> pageQuery(@Valid @ModelAttribute RolePageQueryDto dto) {
        return roleService.pageQuery(dto);
    }

    /**
     * 分页查询已启用角色
     * @param dto 分页查询参数
     * @return 角色分页结果
     */
    @PreAuthorize("hasAuthority('role:query')")
    @GetMapping("/enabled")
    public PageResult<RoleVo> pageQueryEnabled(@Valid @ModelAttribute RoleEnabledPageQueryDto dto) {
        return roleService.pageQueryEnabled(dto);
    }

    /**
     * 获取角色详情
     * @param roleId 角色Id
     * @return 角色信息
     */
    @PreAuthorize("hasAuthority('role:query')")
    @GetMapping("/{rid}")
    public RoleVo getRole(@PathVariable("rid") Long roleId) {
        return roleService.getRole(roleId);
    }

    /**
     * 根据角色编码获取角色详情
     * @param code 角色编码
     * @return 角色信息
     */
    @PreAuthorize("hasAuthority('role:query')")
    @GetMapping("/code/{code}")
    public RoleVo getRoleByCode(@PathVariable String code) {
        return roleService.getRoleByCode(code);
    }

    /**
     * 检查角色编码是否存在
     * 不包含已经逻辑删除的角色
     * @param code 角色编码
     * @return 是否存在
     */
    @PreAuthorize("hasAuthority('role:query')")
    @GetMapping("/code/{code}/exists")
    public boolean existByCode(@PathVariable String code) {
        return roleService.existByCode(code);
    }

    /**
     * 创建角色
     * @param dto 角色创建参数
     * @return 创建后的角色信息
     */
    @PreAuthorize("hasAuthority('role:create')")
    @PostMapping
    public RoleVo createRole(@Valid @RequestBody RoleCreateDto dto) {
        return roleService.createRole(dto);
    }

    /**
     * 更新角色
     * @param roleId 角色Id
     * @param dto 角色更新参数
     * @return 更新后的角色信息
     */
    @PreAuthorize("hasAuthority('role:update')")
    @PostMapping("/{rid}/update")
    public RoleVo updateRole(@PathVariable("rid") Long roleId, @Valid @RequestBody RoleUpdateDto dto) {
        return roleService.updateRole(roleId, dto);
    }

    /**
     * 删除角色
     * @param roleId 角色Id
     */
    @PreAuthorize("hasAuthority('role:delete')")
    @PostMapping("/{rid}/delete")
    public void deleteRole(@PathVariable("rid") Long roleId) {
        roleService.deleteRole(roleId);
    }

    /**
     * 启用角色
     * @param roleId 角色Id
     */
    @PreAuthorize("hasAuthority('role:update')")
    @PostMapping("/{rid}/enable")
    public void enableRole(@PathVariable("rid") Long roleId) {
        roleService.enableRole(roleId);
    }

    /**
     * 禁用角色
     * @param roleId 角色Id
     */
    @PreAuthorize("hasAuthority('role:update')")
    @PostMapping("/{rid}/disable")
    public void disableRole(@PathVariable("rid") Long roleId) {
        roleService.disableRole(roleId);
    }
}