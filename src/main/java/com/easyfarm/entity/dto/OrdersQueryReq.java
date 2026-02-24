package com.easyfarm.entity.dto;

import com.easyfarm.entity.Orders;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class OrdersQueryReq extends PageDto<Orders> {

    @Schema(description = "订单ID")
    private Integer id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "订单状态：0-待支付，1-待发货，2-已发货，3-已完成，4-已取消，5-已退款")
    private Integer status;

}
