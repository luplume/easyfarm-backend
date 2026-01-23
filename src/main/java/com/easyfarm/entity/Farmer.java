package com.easyfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 农户资料表
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Data
@TableName("farmer")
public class Farmer implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 农户ID
     */
    @TableId(value = "farmer_id", type = IdType.AUTO)
    private Integer farmerId;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 认证状态：0-未认证，1-审核中，2-已认证，3-认证失败
     */
    private Integer authStatus;

    /**
     * 认证文件地址
     */
    private String authFileUrl;

    /**
     * 认证时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime authTime;

    /**
     * 农场名称
     */
    private String farmName;

    /**
     * 农场地址
     */
    private String farmAddress;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;


}
