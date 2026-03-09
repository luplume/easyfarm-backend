package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "农户查询请求")
public class FarmerQueryReq extends PageDto {

    private static final long serialVersionUID = 1L;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态列表：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private List<Integer> statusList;

    @Schema(description = "状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private Integer status;

}
