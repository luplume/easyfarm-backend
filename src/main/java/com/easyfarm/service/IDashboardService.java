package com.easyfarm.service;

import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;

public interface IDashboardService {

    AdminStatsVO getAdminStats();

    FarmerStatsVO getFarmerStats();
}