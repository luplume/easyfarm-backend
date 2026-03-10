package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "农户禁用/解禁请求")
public class FarmerToggleStatusReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "农户ID", hidden = true)
    private Integer id;

    @Schema(description = "状态：2-已认证，4-禁用")
    @NotNull(message = "状态不能为空")
    @Min(value = 2, message = "状态值无效")
    @Max(value = 4, message = "状态值无效")
    private Integer status;
}
