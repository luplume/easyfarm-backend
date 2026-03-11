package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "订单明细更新请求")
public class OrderDetailUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "订单明细ID")
    @NotNull(message = "订单明细ID不能为空")
    private Integer id;

    @Schema(description = "商品数量")
    @Min(value = 1, message = "商品数量不能小于1")
    private Integer quantity;

    @Schema(description = "购买时的单价")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    private BigDecimal unitPrice;

    @Schema(description = "该商品的总金额（单价×数量）")
    @DecimalMin(value = "0.01", message = "总金额必须大于0")
    private BigDecimal totalPrice;
}
