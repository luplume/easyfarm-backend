package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "产地信息VO")
public class TraceOriginVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "产地ID")
    private Integer id;

    @Schema(description = "溯源ID")
    private Integer traceabilityId;

    @Schema(description = "产地名称")
    private String originName;

    @Schema(description = "详细地址")
    private String originAddress;

    @Schema(description = "产地环境照片（JSON数组）")
    private String originImages;

    @Schema(description = "产地位置（经纬度）")
    private String originLocation;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
