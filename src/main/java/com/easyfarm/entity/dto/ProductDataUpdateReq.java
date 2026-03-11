package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "商品数据更新请求")
public class ProductDataUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "统计ID")
    @NotNull(message = "统计ID不能为空")
    private Integer id;

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "关联商品ID")
    private Integer productId;

    @Schema(description = "销量")
    @Min(value = 0, message = "销量不能为负数")
    private Integer salesVolume;

    @Schema(description = "浏览量")
    @Min(value = 0, message = "浏览量不能为负数")
    private Integer pageViews;
}
