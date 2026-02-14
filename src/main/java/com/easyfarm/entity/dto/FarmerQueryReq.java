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

    @Schema(description = "农场/农户名称")
    private String farmName;

    @Schema(description = "农场地址")
    private String farmAddress;

    @Schema(description = "认证状态：0-未认证，1-审核中，2-已认证，3-认证失败")
    private Integer authStatus;

}
