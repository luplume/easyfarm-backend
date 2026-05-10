package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "商品查询请求")
public class ProductQueryReq extends PageDto {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品编码")
    @Size(max = 50, message = "商品编码长度不能超过50个字符")
    private String productCode;

    @Schema(description = "商品名称")
    @Size(max = 100, message = "商品名称长度不能超过100个字符")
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

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方向（asc-升序，desc-降序）")
    private String sortOrder;

    @Schema(description = "当前角色（CONSUMER-消费者查询已上架商品，FARMER-农户查询个人商品，ADMIN-管理员查询所有商品）")
    private String currentRole;

}
