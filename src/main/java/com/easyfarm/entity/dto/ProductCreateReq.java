package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "商品创建请求")
public class ProductCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称")
    @NotBlank(message = "商品名称不能为空")
    @Size(min = 1, max = 100, message = "商品名称长度必须在1-100个字符之间")
    private String productName;

    @Schema(description = "单价")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    @Digits(integer = 10, fraction = 2, message = "单价格式不正确，最多保留2位小数")
    private BigDecimal price;

    @Schema(description = "库存数量")
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    private Integer stock;

    @Schema(description = "封面图")
    @Size(max = 500, message = "封面图路径长度不能超过500个字符")
    private String coverImage;

    @Schema(description = "轮播图（JSON数组）")
    @Size(max = 2000, message = "轮播图路径长度不能超过2000个字符")
    private String sliderImages;

    @Schema(description = "商品描述")
    @Size(max = 2000, message = "商品描述长度不能超过2000个字符")
    private String description;

    @Schema(description = "关联分类表ID")
    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;

    @Schema(description = "单位（如：斤、kg、个等）")
    @Size(max = 20, message = "单位长度不能超过20个字符")
    private String unit;
}
