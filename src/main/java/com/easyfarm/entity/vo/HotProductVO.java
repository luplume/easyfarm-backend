package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "热销商品VO")
public class HotProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Integer id;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "库存数量")
    private Integer stock;

    @Schema(description = "状态（0-下架，1-上架）")
    private Integer status;

    @Schema(description = "销量")
    private Integer salesCount;
}
