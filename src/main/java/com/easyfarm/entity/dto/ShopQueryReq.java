package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "店铺查询请求")
public class ShopQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "农户名称")
    private String farmerName;

    @Schema(description = "店铺状态")
    private Integer status;

}
