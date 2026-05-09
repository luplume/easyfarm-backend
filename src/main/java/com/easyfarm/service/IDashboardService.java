package com.easyfarm.service;

import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.CategorySalesVO;
import com.easyfarm.entity.vo.FarmerStatsVO;

import java.util.List;

public interface IDashboardService {

    AdminStatsVO getAdminStats();

    FarmerStatsVO getFarmerStats();

    List<CategorySalesVO> getCategorySales();
}