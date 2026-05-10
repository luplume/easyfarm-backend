package com.easyfarm.controller;

import com.easyfarm.common.Result;
import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.CategorySalesVO;
import com.easyfarm.entity.vo.FarmerDashboardStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.entity.vo.ProductSalesRankVO;
import com.easyfarm.entity.vo.SalesTrendVO;
import com.easyfarm.service.IDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    @GetMapping("/farmer/dashboard")
    @Operation(summary = "获取农户仪表盘数据", description = "获取农户首页仪表盘完整统计数据")
    public Result<FarmerDashboardStatsVO> getFarmerDashboardStats() {
        FarmerDashboardStatsVO stats = dashboardService.getFarmerDashboardStats();
        return Result.success(stats);
    }

    @GetMapping("/admin/category-sales")
    @Operation(summary = "获取分类销售统计", description = "获取各农产品分类的销售金额统计")
    public Result<List<CategorySalesVO>> getCategorySales() {
        List<CategorySalesVO> sales = dashboardService.getCategorySales();
        return Result.success(sales);
    }

    @GetMapping("/admin/sales-trend")
    @Operation(summary = "获取平台销售趋势", description = "获取平台近6个月的销售趋势")
    public Result<List<SalesTrendVO>> getAdminSalesTrend() {
        List<SalesTrendVO> trend = dashboardService.getAdminSalesTrend();
        return Result.success(trend);
    }

    @GetMapping("/farmer/sales-trend")
    @Operation(summary = "获取农户销售趋势", description = "获取当前农户店铺近6个月的销售趋势")
    public Result<List<SalesTrendVO>> getFarmerSalesTrend() {
        List<SalesTrendVO> trend = dashboardService.getFarmerSalesTrend();
        return Result.success(trend);
    }

    @GetMapping("/farmer/product-rank")
    @Operation(summary = "获取商品销量排行", description = "获取当前农户店铺本月商品销量TOP5")
    public Result<List<ProductSalesRankVO>> getProductSalesRank() {
        List<ProductSalesRankVO> rank = dashboardService.getProductSalesRank();
        return Result.success(rank);
    }
}
