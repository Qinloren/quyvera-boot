package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.vo.DashboardVo;
import com.zeeyeh.quyvera.service.AdminDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台工作台 Controller
 * @author Qinloren
 * @date 2027/1/2 19:56
 */
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(
            AdminDashboardService adminDashboardService
    ) {
        this.adminDashboardService = adminDashboardService;
    }

    /**
     * 获取工作台统计数据
     */
    @PreAuthorize("hasAuthority('dashboard:query')")
    @GetMapping
    public DashboardVo getDashboardData() {
        return adminDashboardService.getDashboardData();
    }
}