package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "店铺VO")
public class ShopVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "店铺ID")
    private Integer id;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺头像")
    private String avatar;

    @Schema(description = "店铺描述")
    private String description;

    @Schema(description = "关联农户表ID")
    private Integer farmerId;

    @Schema(description = "店主姓名")
    private String farmerName;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "状态：0-休息中，1-营业中")
    private Integer status;

    @Schema(description = "开店时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime openTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
