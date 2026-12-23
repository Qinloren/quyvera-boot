package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.UserRef;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Qinloren
 * @date 2026/12/22 00:28
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserVo me() {
        return userService.getUser(UserRef.ofUserId(SecurityUtil.getCurrentUserId()));
    }

    @GetMapping("/detail/{user}")
    public UserVo detail(@PathVariable UserRef user) {
        return userService.getUser(user);
    }
}
