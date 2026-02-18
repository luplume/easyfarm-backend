package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "商品数据VO")
public class ProductDataVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "统计ID")
    private Integer id;

    @Schema(description = "统计日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate statDate;

    @Schema(description = "关联商品ID")
    private Integer productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "销量")
    private Integer salesVolume;

    @Schema(description = "浏览量")
    private Integer pageViews;
}
