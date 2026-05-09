package com.easyfarm.controller;

import com.easyfarm.common.Result;
import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.service.IDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "仪表盘", description = "仪表盘数据相关API")
public class DashboardController {

    @Autowired
    private IDashboardService dashboardService;

    @GetMapping("/admin/stats")
    @Operation(summary = "获取管理员统计数据", description = "获取平台整体统计数据")
    public Result<AdminStatsVO> getAdminStats() {
        AdminStatsVO stats = dashboardService.getAdminStats();
        return Result.success(stats);
    }

    @GetMapping("/farmer/stats")
    @Operation(summary = "获取农户统计数据", description = "获取当前农户的店铺统计数据")
    public Result<FarmerStatsVO> getFarmerStats() {
        FarmerStatsVO stats = dashboardService.getFarmerStats();
        return Result.success(stats);
    }
}