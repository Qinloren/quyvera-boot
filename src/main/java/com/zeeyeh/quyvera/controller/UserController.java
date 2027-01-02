package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.dto.user.UserPageQueryDto;
import com.zeeyeh.quyvera.model.dto.user.UserUpdateDto;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.PermissionService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/22 00:28
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PermissionService permissionService;

    public UserController(UserService userService, PermissionService permissionService) {
        this.userService = userService;
        this.permissionService = permissionService;
    }

    @GetMapping("/me")
    public UserVo me() {
        return userService.getUser(UserRef.ofUserId(SecurityUtil.getCurrentUserId()));
    }

    @GetMapping("/me/permissions")
    public List<String> myPermissions() {
        Long userId = SecurityUtil.getCurrentUserId();
        return permissionService.listEnabledPermissionCodesByUserId(userId);
    }

    @PreAuthorize("hasAuthority('user:query')")
    @GetMapping("/detail/{user}")
    public UserVo detail(@PathVariable UserRef user) {
        return userService.getUser(user);
    }

    @PreAuthorize("hasAuthority('user:query')")
    @GetMapping
    public PageResult<UserVo> pageQuery(@Valid @ModelAttribute UserPageQueryDto dto) {
        return userService.pageQuery(dto);
    }

    @PreAuthorize("hasAuthority('user:create')")
    @PostMapping("/create")
    public UserVo create(@Valid @RequestBody UserCreateDto dto) {
        return userService.createUser(dto);
    }

    @PreAuthorize("hasAuthority('user:update')")
    @PostMapping("/update/{uid}")
    public UserVo update(@PathVariable("uid") Long userId, @Valid @RequestBody UserUpdateDto dto) {
        return userService.updateUser(userId, dto);
    }
}
