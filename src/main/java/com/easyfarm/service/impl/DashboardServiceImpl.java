package com.easyfarm.service.impl;

import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.vo.AdminStatsVO;
import com.easyfarm.entity.vo.CategorySalesVO;
import com.easyfarm.entity.vo.FarmerDashboardStatsVO;
import com.easyfarm.entity.vo.FarmerStatsVO;
import com.easyfarm.entity.vo.OrderStatsVO;
import com.easyfarm.entity.vo.ProductSalesRankVO;
import com.easyfarm.entity.vo.SalesTrendVO;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IDashboardService;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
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
    public FarmerDashboardStatsVO getFarmerDashboardStats() {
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
        FarmerDashboardStatsVO stats = new FarmerDashboardStatsVO();

        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);
        BigDecimal todayIncome = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmerId, todayStart, todayEnd);
        stats.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);

        Integer todayOrders = ordersMapper.countByFarmerIdAndTimeRange(farmerId, todayStart, todayEnd);
        stats.setTodayOrders(todayOrders != null ? todayOrders : 0);

        LocalDateTime weekStart = LocalDateTime.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).with(LocalTime.MIN);
        LocalDateTime weekEnd = LocalDateTime.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).with(LocalTime.MAX);
        Integer weekOrders = ordersMapper.countByFarmerIdAndTimeRange(farmerId, weekStart, weekEnd);
        stats.setWeekOrders(weekOrders != null ? weekOrders : 0);

        BigDecimal weekSales = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmerId, weekStart, weekEnd);
        stats.setWeekSales(weekSales != null ? weekSales : BigDecimal.ZERO);

        OrderStatsVO orderStats = ordersMapper.selectFarmerOrderStats(farmerId);
        if (orderStats != null) {
            stats.setUnpaidOrders(orderStats.getFarmerUnpaid() != null ? orderStats.getFarmerUnpaid() : 0);
            stats.setUnshippedOrders(orderStats.getFarmerUnshipped() != null ? orderStats.getFarmerUnshipped() : 0);
            stats.setShippedOrders(orderStats.getFarmerShipped() != null ? orderStats.getFarmerShipped() : 0);
            stats.setReviewOrders(orderStats.getFarmerReview() != null ? orderStats.getFarmerReview() : 0);
            stats.setRefundOrders(orderStats.getFarmerRefund() != null ? orderStats.getFarmerRefund() : 0);
        } else {
            stats.setUnpaidOrders(0);
            stats.setUnshippedOrders(0);
            stats.setShippedOrders(0);
            stats.setReviewOrders(0);
            stats.setRefundOrders(0);
        }

        List<FarmerDashboardStatsVO.DailySalesVO> weeklyTrend = new ArrayList<>();
        String[] dayNames = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        
        for (int i = 0; i < 7; i++) {
            LocalDateTime dayStart = weekStart.plusDays(i);
            LocalDateTime dayEnd = dayStart.with(LocalTime.MAX);
            
            BigDecimal daySales = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmerId, dayStart, dayEnd);
            Integer dayOrders = ordersMapper.countByFarmerIdAndTimeRange(farmerId, dayStart, dayEnd);
            
            FarmerDashboardStatsVO.DailySalesVO dailySales = new FarmerDashboardStatsVO.DailySalesVO();
            dailySales.setDayOfWeek(dayNames[i]);
            dailySales.setSales(daySales != null ? daySales : BigDecimal.ZERO);
            dailySales.setOrders(dayOrders != null ? dayOrders : 0);
            weeklyTrend.add(dailySales);
        }
        stats.setWeeklySalesTrend(weeklyTrend);

        return stats;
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
