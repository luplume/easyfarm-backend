package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "商品数据查询请求")
public class ProductDataQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关联商品ID")
    private Integer productId;

    @Schema(description = "统计日期-开始")
    private LocalDate statDateStart;

    @Schema(description = "统计日期-结束")
    private LocalDate statDateEnd;
}
