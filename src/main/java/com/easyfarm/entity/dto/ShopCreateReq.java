package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "店铺创建请求")
public class ShopCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "关联农户ID")
    @NotNull(message = "农户ID不能为空")
    private Integer farmerId;

    @Schema(description = "店铺名称")
    @NotBlank(message = "店铺名称不能为空")
    @Size(min = 2, max = 50, message = "店铺名称长度必须在2-50个字符之间")
    private String shopName;

    @Schema(description = "店铺描述")
    @Size(max = 500, message = "店铺描述长度不能超过500个字符")
    private String description;

    @Schema(description = "店铺头像")
    @Size(max = 500, message = "店铺头像路径长度不能超过500个字符")
    private String avatar;

    @Schema(description = "省份")
    @NotBlank(message = "省份不能为空")
    @Size(max = 50, message = "省份长度不能超过50个字符")
    private String province;

    @Schema(description = "城市")
    @NotBlank(message = "城市不能为空")
    @Size(max = 50, message = "城市长度不能超过50个字符")
    private String city;

    @Schema(description = "区/县")
    @NotBlank(message = "区/县不能为空")
    @Size(max = 50, message = "区/县长度不能超过50个字符")
    private String district;

    @Schema(description = "详细地址")
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址长度不能超过200个字符")
    private String detailAddress;
}
