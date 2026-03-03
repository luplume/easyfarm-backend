package com.easyfarm.entity.dto;

import com.easyfarm.entity.Farmer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 农户查询请求Dto
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FarmerQueryReq extends PageDto<Farmer> {

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "状态：0-未认证，1-审核中，2-已认证，3-认证失败，4-禁用")
    private Integer status;

}
