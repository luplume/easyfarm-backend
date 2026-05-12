package com.easyfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("message")
@Schema(description = "消息实体")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送方身份ID")
    private Integer senderId;

    @Schema(description = "发送方身份类型: CONSUMER/FARMER/ADMIN")
    private String senderType;

    @Schema(description = "发送方名称(冗余存储)")
    private String senderName;

    @Schema(description = "发送方头像(冗余存储)")
    private String senderAvatar;

    @Schema(description = "接收方身份ID")
    private Integer receiverId;

    @Schema(description = "接收方身份类型: CONSUMER/FARMER/ADMIN")
    private String receiverType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型: 1-文本, 2-图片, 3-订单卡片, 4-商品卡片")
    private Integer msgType;

    @Schema(description = "扩展数据(JSON格式)")
    private String extraData;

    @Schema(description = "消息状态: 0-撤回, 1-正常")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;
}
