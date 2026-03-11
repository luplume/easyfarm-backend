package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "订单明细创建请求")
public class OrderDetailCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "关联订单表ID")
    @NotNull(message = "订单ID不能为空")
    private Integer orderId;

    @Schema(description = "关联商品表ID")
    @NotNull(message = "商品ID不能为空")
    private Integer productId;

    @Schema(description = "商品数量")
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量不能小于1")
    private Integer quantity;

    @Schema(description = "购买时的单价")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    private BigDecimal unitPrice;

    @Schema(description = "该商品的总金额（单价×数量）")
    @NotNull(message = "总金额不能为空")
    @DecimalMin(value = "0.01", message = "总金额必须大于0")
    private BigDecimal totalPrice;
}
