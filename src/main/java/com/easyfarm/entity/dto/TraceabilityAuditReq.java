package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "溯源审核请求")
public class TraceabilityAuditReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "溯源ID")
    @NotNull(message = "溯源ID不能为空")
    private Integer id;

    @Schema(description = "审核状态：1-已通过，2-未通过")
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;

    @Schema(description = "审核备注")
    private String auditRemark;
}
