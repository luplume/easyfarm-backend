package com.easyfarm.entity.dto;

import com.easyfarm.entity.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProductQueryReq extends PageDto<Product> {

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

    @Schema(description = "关联店铺表ID")
    private Integer shopId;

    @Schema(description = "关联分类表ID")
    private Integer categoryId;

    @Schema(description = "状态（0-下架，1-上架）")
    private Integer status;

}
