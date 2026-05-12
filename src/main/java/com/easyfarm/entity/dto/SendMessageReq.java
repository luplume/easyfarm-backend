package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "发送消息请求")
public class SendMessageReq {

    @NotNull(message = "接收方身份ID不能为空")
    @Schema(description = "接收方身份ID (consumer.id 或 farmer.id)")
    private Integer receiverId;

    @NotBlank(message = "接收方身份类型不能为空")
    @Schema(description = "接收方身份类型: CONSUMER/FARMER/ADMIN")
    private String receiverType;

    @Schema(description = "发送方身份类型: CONSUMER/FARMER/ADMIN，不传则自动判断")
    private String senderType;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型: 1-文本, 2-图片, 3-订单卡片, 4-商品卡片, 默认1")
    private Integer msgType = 1;

    @Schema(description = "扩展数据(JSON格式)")
    private String extraData;
}
