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
@TableName("session")
@Schema(description = "会话实体")
public class Session implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "会话ID")
    private Long id;

    @Schema(description = "第一个参与者身份ID")
    private Integer firstParticipantId;

    @Schema(description = "第一个参与者身份类型: CONSUMER/FARMER/ADMIN")
    private String firstParticipantType;

    @Schema(description = "第二个参与者身份ID")
    private Integer secondParticipantId;

    @Schema(description = "第二个参与者身份类型: CONSUMER/FARMER/ADMIN")
    private String secondParticipantType;

    @Schema(description = "最后一条消息内容")
    private String lastMessage;

    @Schema(description = "最后一条消息类型: 1-文本, 2-图片, 3-商品, 4-订单")
    private Integer lastMessageType;

    @Schema(description = "最后消息时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastMessageTime;

    @Schema(description = "第一个参与者未读消息数")
    private Integer firstParticipantUnread;

    @Schema(description = "第二个参与者未读消息数")
    private Integer secondParticipantUnread;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}
