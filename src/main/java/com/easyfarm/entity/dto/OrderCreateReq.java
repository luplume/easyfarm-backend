package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "订单创建请求")
public class OrderCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "订单编号")
    @Size(max = 50, message = "订单编号长度不能超过50个字符")
    private String orderNo;

    @Schema(description = "关联消费者表ID")
    @NotNull(message = "消费者ID不能为空")
    private Integer consumerId;

    @Schema(description = "关联地址表ID")
    @NotNull(message = "地址ID不能为空")
    private Integer addressId;

    @Schema(description = "订单总金额")
    @NotNull(message = "订单总金额不能为空")
    @DecimalMin(value = "0.01", message = "订单总金额必须大于0")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态：0-待支付，1-待发货，2-已发货，3-已完成，4-已取消，5-已退款")
    private Integer status;

    @Schema(description = "购物车ID列表")
    private List<Integer> cartIds;

    @Schema(description = "订单明细列表")
    @NotNull(message = "订单明细不能为空")
    @Valid
    private List<OrderDetailCreateReq> orderDetails;
}
