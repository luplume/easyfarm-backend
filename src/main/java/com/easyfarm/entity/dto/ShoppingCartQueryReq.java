package com.easyfarm.entity.dto;

import com.easyfarm.entity.ShoppingCart;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ShoppingCartQueryReq extends PageDto<ShoppingCart> {

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "关联商品表ID")
    private Integer productId;

}
