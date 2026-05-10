package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "种植信息VO")
public class TracePlantVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "种植ID")
    private Integer id;

    @Schema(description = "溯源ID")
    private Integer traceabilityId;

    @Schema(description = "种植方式")
    private String plantMethod;

    @Schema(description = "播种日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate sowDate;

    @Schema(description = "收获日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate harvestDate;

    @Schema(description = "肥料使用情况")
    private String fertilizer;

    @Schema(description = "农药使用情况")
    private String pesticide;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
