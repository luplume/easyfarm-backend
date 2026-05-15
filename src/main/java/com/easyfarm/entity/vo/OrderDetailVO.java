package com.easyfarm.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "订单明细VO")
public class OrderDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单明细ID")
    private Integer id;

    @Schema(description = "关联订单表ID")
    private Integer orderId;

    @Schema(description = "关联商品表ID")
    private Integer productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品封面图")
    private String coverImage;

    @Schema(description = "商品数量")
    private Integer quantity;

    @Schema(description = "购买时的单价")
    private BigDecimal unitPrice;

    @Schema(description = "该商品的总金额")
    private BigDecimal totalPrice;

    @Schema(description = "商品单位")
    private String unit;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺头像")
    private String shopAvatar;
}
