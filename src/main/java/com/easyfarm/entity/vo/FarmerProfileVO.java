package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "农户个人中心首页VO")
public class FarmerProfileVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "农户ID")
    private Integer farmerId;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "认证状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private Integer authStatus;

    @Schema(description = "认证状态描述")
    private String authStatusDesc;

    @Schema(description = "认证时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime authTime;

    @Schema(description = "店铺ID")
    private Integer shopId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺Logo")
    private String shopLogo;

    @Schema(description = "店铺简介")
    private String shopIntro;

    @Schema(description = "店铺状态：0-休息中，1-营业中")
    private Integer shopStatus;

    @Schema(description = "本月销售额")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal monthSales;

    @Schema(description = "本月订单数")
    private Integer monthOrders;

    @Schema(description = "待处理订单数")
    private Integer pendingOrders;

    @Schema(description = "在售商品数")
    private Integer onSaleProducts;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;
}
