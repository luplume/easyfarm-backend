package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "购物车创建请求")
public class CartCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "消费者ID")
    @NotNull(message = "消费者ID不能为空")
    private Integer consumerId;

    @Schema(description = "商品ID")
    @NotNull(message = "商品ID不能为空")
    private Integer productId;

    @Schema(description = "商品数量")
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量不能小于1")
    private Integer quantity;
}
