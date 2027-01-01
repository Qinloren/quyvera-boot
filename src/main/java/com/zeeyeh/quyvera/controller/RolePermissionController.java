package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.dto.relation.RolePermissionBatchDto;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.service.RolePermissionService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2027/1/1 15:11
 */
@RestController
@RequestMapping("/api/roles/{rid}/permissions")
@RequiredArgsConstructor
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;

    /**
     * 查询角色拥有的权限
     * @param roleId 角色Id
     * @return 权限列表
     */
    @PreAuthorize("hasAuthority('role:permission:query')")
    @GetMapping
    public List<PermissionVo> listRolePermissions(@PathVariable("rid") Long roleId) {
        return rolePermissionService.listRolePermissions(roleId);
    }

    /**
     * 批量分配权限
     * @param roleId 角色Id
     * @param dto 批量分配参数
     */
    @PreAuthorize("hasAuthority('role:permission:assign')")
    @PostMapping
    public void assignPermissions(@PathVariable("rid") Long roleId, @Valid @RequestBody RolePermissionBatchDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        rolePermissionService.assignPermissions(roleId, dto.getPermissionIds(), operatorId);
    }

    /**
     * 批量移除权限
     * @param roleId 角色Id
     * @param dto 批量移除参数
     */
    @PreAuthorize("hasAuthority('role:permission:assign')")
    @PostMapping("/remove")
    public void removePermissions(@PathVariable("rid") Long roleId, @Valid @RequestBody RolePermissionBatchDto dto) {
        rolePermissionService.removePermissions(roleId, dto.getPermissionIds());
    }
}