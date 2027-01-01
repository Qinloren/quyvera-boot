package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.dto.relation.UserRoleBatchDto;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.service.UserRoleService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2027/1/1 15:23
 */
@RestController
@RequestMapping("/api/users/{uid}/roles")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    /**
     * 查询用户拥有的角色
     * @param userId 用户Id
     * @return 角色列表
     */
    @PreAuthorize("hasAuthority('user:role:query')")
    @GetMapping
    public List<RoleVo> listUserRoles(@PathVariable("uid") Long userId) {
        return userRoleService.listUserRoles(userId);
    }

    /**
     * 批量分配角色
     *
     * @param userId 用户Id
     * @param dto 批量分配参数
     */
    @PreAuthorize("hasAuthority('user:role:assign')")
    @PostMapping
    public void assignRoles(@PathVariable("uid") Long userId, @Valid @RequestBody UserRoleBatchDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        userRoleService.assignRoles(userId, dto.getRoleIds(), operatorId);
    }

    /**
     * 批量移除角色
     * @param userId 用户Id
     * @param dto 批量移除参数
     */
    @PreAuthorize("hasAuthority('user:role:assign')")
    @PostMapping("/remove")
    public void removeRoles(@PathVariable("uid") Long userId, @Valid @RequestBody UserRoleBatchDto dto) {
        userRoleService.removeRoles(userId, dto.getRoleIds());
    }
}