package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "店铺数据查询请求")
public class ShopDataQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关联店铺ID")
    private Integer shopId;

    @Schema(description = "统计日期-开始")
    private LocalDate statDateStart;

    @Schema(description = "统计日期-结束")
    private LocalDate statDateEnd;
}
