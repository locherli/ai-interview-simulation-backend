package com.example.ai_interview.controller;

import com.example.ai_interview.dto.admin.DashboardDto;
import com.example.ai_interview.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 管理后台 Dashboard 概览接口 */
@Tag(name = "6. 管理后台 - Dashboard", description = "数据概览与统计趋势（仅管理员）")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(AdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "首页数据概览", description = "返回用户数、题库数、面试数、平均分、分类分布、7日趋势与最近面试")
    @GetMapping
    public DashboardDto overview() {
        return dashboardService.overview();
    }
}
