package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Orders;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrderStatsVO;
import com.easyfarm.entity.vo.OrdersVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    IPage<OrdersVO> selectOrdersPage(
            IPage<OrdersVO> page,
            @Param("queryReq") OrdersQueryReq queryReq
    );

    OrderStatsVO selectConsumerOrderStats(@Param("consumerId") Integer consumerId);

    OrderStatsVO selectFarmerOrderStats(@Param("farmerId") Integer farmerId);

    OrderStatsVO selectAdminOrderStats();

    List<OrderDetailVO> selectOrderDetailsByOrderId(@Param("orderId") Integer orderId);

    OrdersVO selectOrderDetailById(@Param("id") Integer id);

    java.math.BigDecimal sumTotalAmount();

    Integer countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    java.math.BigDecimal sumTotalAmountByFarmerIdAndTimeRange(
            @Param("farmerId") Integer farmerId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    Integer countByFarmerIdAndTimeRange(
            @Param("farmerId") Integer farmerId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    Integer countPendingOrdersByFarmerId(@Param("farmerId") Integer farmerId);

    List<com.easyfarm.entity.vo.CategorySalesVO> sumTotalAmountByCategory();

    java.math.BigDecimal sumTotalAmountByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<com.easyfarm.entity.vo.CategorySalesVO> sumTotalAmountByCategoryAndTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    List<com.easyfarm.entity.vo.SalesTrendVO> getAdminSalesTrend();

    List<com.easyfarm.entity.vo.SalesTrendVO> getFarmerSalesTrend(@Param("farmerId") Integer farmerId);

    List<com.easyfarm.entity.vo.ProductSalesRankVO> getProductSalesRank(@Param("farmerId") Integer farmerId);
}
