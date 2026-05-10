package com.easyfarm.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "店铺数据概览VO")
public class ShopStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总销售额")
    private BigDecimal totalSales;

    @Schema(description = "总订单数")
    private Integer totalOrders;

    @Schema(description = "总商品数")
    private Integer totalProducts;

    @Schema(description = "月销售额")
    private BigDecimal monthlySales;

    @Schema(description = "月订单数")
    private Integer monthlyOrders;
}
