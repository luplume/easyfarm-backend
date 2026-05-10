package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "溯源信息VO")
public class TraceabilityVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "溯源ID")
    private Integer id;

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "商品ID")
    private Integer productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "生产批次")
    private String batchNo;

    @Schema(description = "农户ID")
    private Integer farmerId;

    @Schema(description = "农户名称")
    private String farmerName;

    @Schema(description = "二维码图片URL")
    private String qrCodeUrl;

    @Schema(description = "状态：0-草稿，1-已发布，2-已下架")
    private Integer status;

    @Schema(description = "审核状态：0-待审核，1-已通过，2-未通过")
    private Integer auditStatus;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "备注说明")
    private String remark;

    @Schema(description = "产地信息")
    private TraceOriginVO origin;

    @Schema(description = "种植信息")
    private TracePlantVO plant;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
