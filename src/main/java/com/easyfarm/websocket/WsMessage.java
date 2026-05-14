package com.easyfarm.websocket;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WsMessage<T> {

    private String type;
    private T data;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime timestamp;

    public WsMessage() {
        this.timestamp = LocalDateTime.now();
    }

    public WsMessage(String type, T data) {
        this.type = type;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> WsMessage<T> of(String type, T data) {
        return new WsMessage<>(type, data);
    }

    public static WsMessage<Void> pong() {
        return new WsMessage<>("PONG", null);
    }

    public static final String TYPE_NEW_MESSAGE = "NEW_MESSAGE";
    public static final String TYPE_RECALL = "RECALL";
    public static final String TYPE_READ = "READ";
    public static final String TYPE_PONG = "PONG";
    public static final String TYPE_PING = "PING";
    public static final String TYPE_AI_SUGGESTION = "AI_SUGGESTION";
    public static final String TYPE_AI_REPLY = "AI_REPLY";
}
