package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "店铺数据更新请求")
public class ShopDataUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "统计ID")
    @NotNull(message = "统计ID不能为空")
    private Integer id;

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "关联店铺ID")
    private Integer shopId;

    @Schema(description = "订单数")
    @Min(value = 0, message = "订单数不能为负数")
    private Integer orderCount;

    @Schema(description = "销售额")
    @DecimalMin(value = "0.0", message = "销售额不能为负数")
    private BigDecimal salesAmount;
}
