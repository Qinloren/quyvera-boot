package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionUpdateDto;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.service.PermissionService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限表 Controller接口
 * @author Qinloren
 * @date 2027/1/1 14:52
 */
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 权限分页查询
     * @param dto 分页查询参数
     * @return 权限分页结果
     */
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping
    public PageResult<PermissionVo> pageQuery(@Valid @ModelAttribute PermissionPageQueryDto dto) {
        return permissionService.pageQuery(dto);
    }

    /**
     * 获取当前登录用户的权限编码
     * @return 权限编码集合
     */
    @GetMapping("/me/permissions")
    public List<String> myPermissions() {
        Long userId = SecurityUtil.getCurrentUserId();
        return permissionService.listEnabledPermissionCodesByUserId(userId);
    }

    /**
     * 已启用权限分页查询
     * @param dto 分页查询参数
     * @return 权限分页结果
     */
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/enabled")
    public PageResult<PermissionVo> pageQueryEnabled(@Valid @ModelAttribute PermissionEnabledPageQueryDto dto) {
        return permissionService.pageQueryEnabled(dto);
    }

    /**
     * 根据Id获取权限
     * @param permissionId 权限Id
     * @return 权限信息
     */
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/{pid}")
    public PermissionVo getPermission(@PathVariable("pid") Long permissionId) {
        return permissionService.getPermission(permissionId);
    }

    /**
     * 根据权限编码获取权限
     * @param code 权限编码
     * @return 权限信息
     */
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/code/{code}")
    public PermissionVo getPermissionByCode(@PathVariable("code") String code) {
        return permissionService.getPermissionByCode(code);
    }

    /**
     * 检查权限编码是否存在
     * @param code 权限编码
     * @return 是否存在
     */
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/code/{code}/exists")
    public boolean existByCode(@PathVariable("code") String code) {
        return permissionService.existByCode(code);
    }

    /**
     * 创建自定义权限
     * @param dto 权限创建参数
     * @return 创建后的权限信息
     */
    @PreAuthorize("hasAuthority('permission:create')")
    @PostMapping
    public PermissionVo createPermission(@Valid @RequestBody PermissionCreateDto dto) {
        return permissionService.createPermission(dto);
    }

    /**
     * 修改权限
     * @param permissionId 权限Id
     * @param dto 权限修改参数
     * @return 修改后的权限信息
     */
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/{pid}/update")
    public PermissionVo updatePermission(@PathVariable("pid") Long permissionId, @Valid @RequestBody PermissionUpdateDto dto) {
        return permissionService.updatePermission(permissionId, dto);
    }

    /**
     * 删除权限
     * @param permissionId 权限Id
     */
    @PreAuthorize("hasAuthority('permission:delete')")
    @PostMapping("/{pid}/delete")
    public void deletePermission(@PathVariable("pid") Long permissionId) {
        permissionService.deletePermission(permissionId);
    }

    /**
     * 启用权限
     * @param permissionId 权限Id
     */
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/{pid}/enable")
    public void enablePermission(@PathVariable("pid") Long permissionId) {
        permissionService.enablePermission(permissionId);
    }

    /**
     * 禁用权限
     * @param permissionId 权限Id
     */
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/{pid}/disable")
    public void disablePermission(@PathVariable("pid") Long permissionId) {
        permissionService.disablePermission(permissionId);
    }
}