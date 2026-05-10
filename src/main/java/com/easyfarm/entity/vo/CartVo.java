package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "购物车信息VO")
public class CartVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "购物车ID")
    private Integer id;

    @Schema(description = "消费者ID")
    private Integer consumerId;

    @Schema(description = "消费者昵称")
    private String consumerNickname;

    @Schema(description = "商品ID")
    private Integer productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品封面图")
    private String productCoverImage;

    @Schema(description = "商品单价")
    private BigDecimal productPrice;

    @Schema(description = "商品库存")
    private Integer productStock;

    @Schema(description = "商品规格")
    private String productSpec;

    @Schema(description = "商品单位")
    private String productUnit;

    @Schema(description = "商品数量")
    private Integer quantity;

    @Schema(description = "小计金额")
    private BigDecimal subtotal;

    @Schema(description = "店铺ID")
    private Integer shopId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺头像")
    private String shopAvatar;

    @Schema(description = "是否失效（库存不足或商品下架）")
    private Boolean isInvalid;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
