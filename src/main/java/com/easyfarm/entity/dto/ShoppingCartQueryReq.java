package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "购物车查询请求")
public class ShoppingCartQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "关联商品表ID")
    private Integer productId;

}
