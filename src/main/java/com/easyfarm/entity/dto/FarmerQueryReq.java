package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "农户查询请求")
public class FarmerQueryReq extends PageDto {

    private static final long serialVersionUID = 1L;

    @Schema(description = "真实姓名")
    @Size(max = 50, message = "真实姓名长度不能超过50个字符")
    private String realName;

    @Schema(description = "身份证号")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", message = "身份证号格式不正确")
    private String idCard;

    @Schema(description = "地址")
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    @Schema(description = "状态列表：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private List<Integer> statusList;

    @Schema(description = "状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private Integer status;

}
