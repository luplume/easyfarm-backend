package com.easyfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 商品信息表
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Data
@TableName("product")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableId(value = "product_id", type = IdType.AUTO)
    private Integer productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 主图地址
     */
    private String mainImageUrl;

    /**
     * 轮播图地址列表（逗号分隔）
     */
    private String sliderImageUrls;

    /**
     * 商品描述
     */
    private String productDesc;

    /**
     * 关联农户表ID
     */
    private Integer farmerId;

    /**
     * 关联店铺表ID
     */
    private Integer shopId;

    /**
     * 关联分类表ID
     */
    private Integer categoryId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 状态（0-下架，1-上架）
     */
    private Integer status;


}
