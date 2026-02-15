package com.easyfarm.entity.dto;

import com.easyfarm.entity.ProductData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProductDataQueryReq extends PageDto<ProductData> {

    @Schema(description = "关联商品表ID")
    private Integer productId;

}
