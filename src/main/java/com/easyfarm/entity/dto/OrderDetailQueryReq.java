package com.easyfarm.entity.dto;

import com.easyfarm.entity.OrderDetail;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class OrderDetailQueryReq extends PageDto<OrderDetail> {

    @Schema(description = "关联订单表ID")
    private Integer orderId;

    @Schema(description = "关联商品表ID")
    private Integer productId;

}
