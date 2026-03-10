package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "农户审核请求")
public class FarmerAuditReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "农户ID", hidden = true)
    private Integer id;

    @Schema(description = "状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值无效")
    @Max(value = 4, message = "状态值无效")
    private Integer status;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
}
