package com.easyfarm.service.impl;

import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class DashboardServiceImpl implements IDashboardService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private FarmerMapper farmerMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public AdminStatsVO getAdminStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        Long totalTransactionAmount = ordersMapper.sumTotalAmount();
        if (totalTransactionAmount == null) {
            totalTransactionAmount = 0L;
        }

        Integer todayOrders = ordersMapper.countByTimeRange(startOfDay, endOfDay);
        if (todayOrders == null) {
            todayOrders = 0;
        }

        Integer activeFarmers = farmerMapper.countByStatus(Constants.FARMER_STATUS_APPROVED);
        if (activeFarmers == null) {
            activeFarmers = 0;
        }

        Integer pendingFarmers = farmerMapper.countByStatus(Constants.FARMER_STATUS_AUDITING);
        if (pendingFarmers == null) {
            pendingFarmers = 0;
        }

        return new AdminStatsVO(totalTransactionAmount, todayOrders, activeFarmers, pendingFarmers);
    }

    @Override
    public FarmerStatsVO getFarmerStats() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }

        Farmer farmer = farmerMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (farmer == null) {
            throw new RuntimeException("农户信息不存在");
        }

        Integer farmerId = farmer.getId();
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        Long todaySales = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmerId, startOfDay, endOfDay);
        if (todaySales == null) {
            todaySales = 0L;
        }

        Integer todayOrders = ordersMapper.countByFarmerIdAndTimeRange(farmerId, startOfDay, endOfDay);
        if (todayOrders == null) {
            todayOrders = 0;
        }

        Integer pendingOrders = ordersMapper.countPendingOrdersByFarmerId(farmerId);
        if (pendingOrders == null) {
            pendingOrders = 0;
        }

        Integer onSaleProducts = productMapper.countOnSaleByFarmerId(farmerId);
        if (onSaleProducts == null) {
            onSaleProducts = 0;
        }

        return new FarmerStatsVO(todaySales, todayOrders, pendingOrders, onSaleProducts);
    }
}