package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "消息VO")
public class MessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送方身份ID")
    private Integer senderId;

    @Schema(description = "发送方身份类型")
    private String senderType;

    @Schema(description = "发送方名称")
    private String senderName;

    @Schema(description = "发送方头像")
    private String senderAvatar;

    @Schema(description = "接收方身份ID")
    private Integer receiverId;

    @Schema(description = "接收方身份类型")
    private String receiverType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型: 1-文本, 2-图片, 3-订单卡片, 4-商品卡片")
    private Integer msgType;

    @Schema(description = "扩展数据")
    private String extraData;

    @Schema(description = "消息状态: 0-撤回, 1-正常")
    private Integer status;

    @Schema(description = "是否是自己发送的")
    private Boolean isSelf;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;
}
