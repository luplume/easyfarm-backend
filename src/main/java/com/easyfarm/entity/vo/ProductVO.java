package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "商品VO")
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Integer id;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "库存数量")
    private Integer stock;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "轮播图（JSON数组）")
    private String sliderImages;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "单位（如：斤、kg、个等）")
    private String unit;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

    @Schema(description = "农户名称")
    private String farmerName;

    @Schema(description = "关联店铺表ID")
    private Integer shopId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺头像")
    private String shopAvatar;

    @Schema(description = "店铺描述")
    private String shopDescription;

    @Schema(description = "关联分类表ID")
    private Integer categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类完整路径")
    private String categoryPath;

    @Schema(description = "状态（0-下架，1-上架）")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;

    @Schema(description = "销量")
    private Integer salesCount;
}
