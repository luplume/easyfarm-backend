package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "店铺更新请求")
public class ShopUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "店铺ID")
    @NotNull(message = "店铺ID不能为空")
    private Integer id;

    @Schema(description = "店铺名称")
    @Size(min = 2, max = 50, message = "店铺名称长度必须在2-50个字符之间")
    private String shopName;

    @Schema(description = "店铺描述")
    @Size(max = 500, message = "店铺描述长度不能超过500个字符")
    private String description;

    @Schema(description = "店铺头像")
    @Size(max = 500, message = "店铺头像路径长度不能超过500个字符")
    private String avatar;

    @Schema(description = "省份")
    @Size(max = 50, message = "省份长度不能超过50个字符")
    private String province;

    @Schema(description = "城市")
    @Size(max = 50, message = "城市长度不能超过50个字符")
    private String city;

    @Schema(description = "区/县")
    @Size(max = 50, message = "区/县长度不能超过50个字符")
    private String district;

    @Schema(description = "详细地址")
    @Size(max = 200, message = "详细地址长度不能超过200个字符")
    private String detailAddress;

    @Schema(description = "状态：0-休息中，1-营业中")
    private Integer status;
}
