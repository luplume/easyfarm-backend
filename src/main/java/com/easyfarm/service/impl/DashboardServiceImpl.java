package com.easyfarm.service.impl;

import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.CategorySalesVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.entity.vo.ProductSalesRankVO;
import com.easyfarm.entity.vo.SalesTrendVO;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IDashboardService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);

        BigDecimal monthTransactionAmount = ordersMapper.sumTotalAmountByTimeRange(startOfMonth, endOfMonth);
        if (monthTransactionAmount == null) {
            monthTransactionAmount = BigDecimal.ZERO;
        }

        Integer monthOrders = ordersMapper.countByTimeRange(startOfMonth, endOfMonth);
        if (monthOrders == null) {
            monthOrders = 0;
        }

        Integer activeFarmers = farmerMapper.countByStatus(Constants.FARMER_STATUS_APPROVED);
        if (activeFarmers == null) {
            activeFarmers = 0;
        }

        Integer pendingFarmers = farmerMapper.countByStatus(Constants.FARMER_STATUS_AUDITING);
        if (pendingFarmers == null) {
            pendingFarmers = 0;
        }

        return new AdminStatsVO(monthTransactionAmount, monthOrders, activeFarmers, pendingFarmers);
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
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);

        BigDecimal monthSales = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmerId, startOfMonth, endOfMonth);
        if (monthSales == null) {
            monthSales = BigDecimal.ZERO;
        }

        Integer monthOrders = ordersMapper.countByFarmerIdAndTimeRange(farmerId, startOfMonth, endOfMonth);
        if (monthOrders == null) {
            monthOrders = 0;
        }

        Integer pendingOrders = ordersMapper.countPendingOrdersByFarmerId(farmerId);
        if (pendingOrders == null) {
            pendingOrders = 0;
        }

        Integer onSaleProducts = productMapper.countOnSaleByFarmerId(farmerId);
        if (onSaleProducts == null) {
            onSaleProducts = 0;
        }

        return new FarmerStatsVO(monthSales, monthOrders, pendingOrders, onSaleProducts);
    }

    @Override
    public List<CategorySalesVO> getCategorySales() {
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);

        List<CategorySalesVO> result = ordersMapper.sumTotalAmountByCategoryAndTimeRange(startOfMonth, endOfMonth);
        if (result == null) {
            return Collections.emptyList();
        }
        return result;
    }

    @Override
    public List<SalesTrendVO> getAdminSalesTrend() {
        List<SalesTrendVO> result = ordersMapper.getAdminSalesTrend();
        if (result == null) {
            return Collections.emptyList();
        }
        return result;
    }

    @Override
    public List<SalesTrendVO> getFarmerSalesTrend() {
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

        List<SalesTrendVO> result = ordersMapper.getFarmerSalesTrend(farmer.getId());
        if (result == null) {
            return Collections.emptyList();
        }
        return result;
    }

    @Override
    public List<ProductSalesRankVO> getProductSalesRank() {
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

        List<ProductSalesRankVO> result = ordersMapper.getProductSalesRank(farmer.getId());
        if (result == null) {
            return Collections.emptyList();
        }
        return result;
    }
}
