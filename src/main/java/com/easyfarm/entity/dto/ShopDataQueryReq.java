package com.easyfarm.entity.dto;

import com.easyfarm.entity.ShopData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ShopDataQueryReq extends PageDto<ShopData> {

    @Schema(description = "关联店铺表ID")
    private Integer shopId;

}
