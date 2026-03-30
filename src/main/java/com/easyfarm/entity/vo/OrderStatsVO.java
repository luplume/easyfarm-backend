package com.easyfarm.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "订单统计VO")
public class OrderStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "待付款订单数")
    private Integer unpaid;

    @Schema(description = "待发货订单数")
    private Integer unshipped;

    @Schema(description = "待收货订单数")
    private Integer shipped;

    @Schema(description = "待评价订单数")
    private Integer review;

    @Schema(description = "退款/售后订单数")
    private Integer refund;
}
