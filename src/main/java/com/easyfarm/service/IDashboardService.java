package com.easyfarm.service;

import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.CategorySalesVO;
import com.easyfarm.entity.vo.FarmerDashboardStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.entity.vo.ProductSalesRankVO;
import com.easyfarm.entity.vo.SalesTrendVO;

import java.util.List;

public interface IDashboardService {

    AdminStatsVO getAdminStats();

    FarmerStatsVO getFarmerStats();

    FarmerDashboardStatsVO getFarmerDashboardStats();

    List<CategorySalesVO> getCategorySales();

    List<SalesTrendVO> getAdminSalesTrend();

    List<SalesTrendVO> getFarmerSalesTrend();

    List<ProductSalesRankVO> getProductSalesRank();
}