package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "订单查询请求")
public class OrdersQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Integer id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "订单状态：0-待支付，1-待发货，2-已发货，3-已完成，4-已取消，5-已退款")
    private Integer status;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

    @Schema(description = "查询角色：consumer-消费者订单，farmer-农户订单")
    private String queryRole;

}
