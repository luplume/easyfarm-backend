package com.easyfarm.entity.vo;

import lombok.Data;

@Data
public class AiSuggestionVO {

    private Long sessionId;

    private Long messageId;

    private String recommended;

    private String formal;

    private String brief;
}
