package com.easyfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 内容运营表
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Data
@TableName("content_operation")
public class ContentOperation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 内容ID
     */
    @TableId(value = "content_id", type = IdType.AUTO)
    private Integer contentId;

    /**
     * 标题
     */
    private String title;

    /**
     * 类型（资讯/活动等）
     */
    private String type;

    /**
     * 封面图地址
     */
    private String coverUrl;

    /**
     * 内容详情
     */
    private String contentDesc;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;


}
