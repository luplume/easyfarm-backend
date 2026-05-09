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

    @Schema(description = "消费者待付款订单数")
    private Integer consumerUnpaid;

    @Schema(description = "消费者待发货订单数")
    private Integer consumerUnshipped;

    @Schema(description = "消费者待收货订单数")
    private Integer consumerShipped;

    @Schema(description = "消费者待评价订单数")
    private Integer consumerReview;

    @Schema(description = "消费者退款/售后订单数")
    private Integer consumerRefund;

    @Schema(description = "农户待付款订单数")
    private Integer farmerUnpaid;

    @Schema(description = "农户待发货订单数")
    private Integer farmerUnshipped;

    @Schema(description = "农户待收货订单数")
    private Integer farmerShipped;

    @Schema(description = "农户待评价订单数")
    private Integer farmerReview;

    @Schema(description = "农户退款/售后订单数")
    private Integer farmerRefund;
}
