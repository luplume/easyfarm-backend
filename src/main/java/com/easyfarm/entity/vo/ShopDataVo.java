package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "店铺数据VO")
public class ShopDataVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "统计ID")
    private Integer id;

    @Schema(description = "统计日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate statDate;

    @Schema(description = "关联店铺ID")
    private Integer shopId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "订单数")
    private Integer orderCount;

    @Schema(description = "销售额")
    private BigDecimal salesAmount;
}
