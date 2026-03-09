package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "商品查询请求")
public class ProductQueryReq extends PageDto {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

    @Schema(description = "关联店铺表ID")
    private Integer shopId;

    @Schema(description = "关联分类表ID")
    private Integer categoryId;

    @Schema(description = "分类ID列表（包含子分类）", hidden = true)
    private List<Integer> categoryIds;

    @Schema(description = "状态（0-下架，1-上架）")
    private Integer status;

}
