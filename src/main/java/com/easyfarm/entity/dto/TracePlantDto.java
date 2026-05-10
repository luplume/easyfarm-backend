package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "种植信息DTO")
public class TracePlantDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "种植方式")
    @NotBlank(message = "种植方式不能为空")
    @Size(max = 50, message = "种植方式长度不能超过50个字符")
    private String plantMethod;

    @Schema(description = "播种日期")
    @NotNull(message = "播种日期不能为空")
    private LocalDate sowDate;

    @Schema(description = "收获日期")
    @NotNull(message = "收获日期不能为空")
    private LocalDate harvestDate;

    @Schema(description = "肥料使用情况")
    @Size(max = 1000, message = "肥料使用情况长度不能超过1000个字符")
    private String fertilizer;

    @Schema(description = "农药使用情况")
    @Size(max = 1000, message = "农药使用情况长度不能超过1000个字符")
    private String pesticide;
}
