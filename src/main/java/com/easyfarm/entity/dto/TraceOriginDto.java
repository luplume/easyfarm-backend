package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "产地信息DTO")
public class TraceOriginDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "产地名称")
    @NotBlank(message = "产地名称不能为空")
    @Size(max = 200, message = "产地名称长度不能超过200个字符")
    private String originName;

    @Schema(description = "详细地址")
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 500, message = "详细地址长度不能超过500个字符")
    private String originAddress;

    @Schema(description = "产地环境照片（JSON数组）")
    @Size(max = 2000, message = "产地环境照片长度不能超过2000个字符")
    private String originImages;

    @Schema(description = "产地位置（经纬度）")
    @Size(max = 100, message = "产地位置长度不能超过100个字符")
    private String originLocation;
}
