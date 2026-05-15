package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "订单VO")
public class OrdersVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Integer id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "消费者昵称")
    private String consumerNickname;

    @Schema(description = "消费者真实姓名")
    private String consumerRealName;

    @Schema(description = "消费者手机号")
    private String consumerPhone;

    @Schema(description = "消费者头像")
    private String consumerAvatar;

    @Schema(description = "关联地址表ID")
    private Integer addressId;

    @Schema(description = "收货人姓名")
    private String receiver;

    @Schema(description = "收货人电话")
    private String phone;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "完整地址")
    private String fullAddress;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态：0-待支付，1-待发货，2-已发货，3-已完成，4-已取消，5-已退款")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime shipTime;

    @Schema(description = "收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime receiveTime;

    @Schema(description = "订单明细列表")
    private List<OrderDetailVO> orderDetails;

    @Schema(description = "商品数量合计")
    private Integer totalQuantity;
}
