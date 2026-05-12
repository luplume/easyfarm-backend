package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "会话列表VO")
public class SessionVO {

    @Schema(description = "会话ID")
    private Long id;

    @Schema(description = "对方身份ID")
    private Integer targetId;

    @Schema(description = "对方身份类型: CONSUMER/FARMER/ADMIN")
    private String targetType;

    @Schema(description = "对方名称")
    private String targetName;

    @Schema(description = "对方头像")
    private String targetAvatar;

    @Schema(description = "最后一条消息")
    private String lastMessage;

    @Schema(description = "最后一条消息类型: 1-文本, 2-图片, 3-商品, 4-订单")
    private Integer lastMessageType;

    @Schema(description = "最后消息时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastMessageTime;

    @Schema(description = "未读消息数")
    private Integer unreadCount;

    @Schema(description = "待处理订单数(待发货)")
    private Integer pendingOrderCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;
}
