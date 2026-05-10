package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "溯源信息查询请求")
public class TraceabilityQueryReq extends PageDto {
    private static final long serialVersionUID = 1L;

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "商品ID")
    private Integer productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "生产批次")
    private String batchNo;

    @Schema(description = "农户ID")
    private Integer farmerId;

    @Schema(description = "状态：0-未发布，1-已发布，2-已下架")
    private Integer status;

    @Schema(description = "审核状态：0-待审核，1-已通过，2-未通过")
    private Integer auditStatus;

    @Schema(description = "当前角色")
    private String currentRole;
}
