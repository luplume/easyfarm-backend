package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "溯源信息创建请求")
public class TraceabilityCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    @NotNull(message = "商品ID不能为空")
    private Integer productId;

    @Schema(description = "生产批次")
    @NotBlank(message = "生产批次不能为空")
    @Size(max = 100, message = "生产批次长度不能超过100个字符")
    private String batchNo;

    @Schema(description = "备注说明")
    @Size(max = 1000, message = "备注说明长度不能超过1000个字符")
    private String remark;

    @Schema(description = "产地信息")
    private TraceOriginDto origin;

    @Schema(description = "种植信息")
    private TracePlantDto plant;
}
