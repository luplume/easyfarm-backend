package com.easyfarm.entity.dto;

import com.easyfarm.entity.Shop;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ShopQueryReq extends PageDto<Shop> {

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

}
