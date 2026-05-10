package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "农户认证申请请求")
public class FarmerAuthReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    @Size(min = 2, max = 50, message = "真实姓名长度必须在2-50个字符之间")
    private String realName;

    @Schema(description = "身份证号")
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", message = "身份证号格式不正确")
    private String idCard;

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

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

    @Schema(description = "店铺名称")
    @NotBlank(message = "店铺名称不能为空")
    @Size(max = 100, message = "店铺名称长度不能超过100个字符")
    private String shopName;

    @Schema(description = "店铺简介")
    @Size(max = 500, message = "店铺简介长度不能超过500个字符")
    private String shopIntro;

    @Schema(description = "身份证正面图片")
    @NotBlank(message = "身份证正面图片不能为空")
    @Size(max = 500, message = "身份证正面图片路径长度不能超过500个字符")
    private String idCardFront;

    @Schema(description = "身份证反面图片")
    @NotBlank(message = "身份证反面图片不能为空")
    @Size(max = 500, message = "身份证反面图片路径长度不能超过500个字符")
    private String idCardBack;

    @Schema(description = "认证图片（已废弃，使用idCardFront和idCardBack）")
    @Size(max = 500, message = "认证图片路径长度不能超过500个字符")
    private String certificationImage;
}
