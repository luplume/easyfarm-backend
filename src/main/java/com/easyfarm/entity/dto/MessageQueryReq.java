package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "消息列表查询请求")
public class MessageQueryReq {

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "当前页", example = "1")
    private Integer current = 1;

    @Schema(description = "每页大小", example = "50")
    private Integer size = 50;
}
