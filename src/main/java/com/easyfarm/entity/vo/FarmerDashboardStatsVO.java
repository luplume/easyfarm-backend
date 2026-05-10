package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "农户仪表盘统计VO")
public class FarmerDashboardStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "今日收入")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal todayIncome;

    @Schema(description = "今日订单数")
    private Integer todayOrders;

    @Schema(description = "本周订单数")
    private Integer weekOrders;

    @Schema(description = "本周销售额")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal weekSales;

    @Schema(description = "待付款订单数")
    private Integer unpaidOrders;

    @Schema(description = "待发货订单数")
    private Integer unshippedOrders;

    @Schema(description = "运输中订单数")
    private Integer shippedOrders;

    @Schema(description = "待评价订单数")
    private Integer reviewOrders;

    @Schema(description = "售后中订单数")
    private Integer refundOrders;

    @Schema(description = "本周销售趋势")
    private List<DailySalesVO> weeklySalesTrend;

    @Data
    @Schema(description = "每日销售数据")
    public static class DailySalesVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "日期（周几）")
        private String dayOfWeek;

        @Schema(description = "销售额")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
        private BigDecimal sales;

        @Schema(description = "订单数")
        private Integer orders;
    }
}
