package com.easyfarm.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager sessionManager;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer userId = getUserId(session);
        if (userId != null) {
            sessionManager.addSession(userId, session);
            log.info("WebSocket连接建立: userId={}, sessionId={}", userId, session.getId());
        } else {
            log.warn("WebSocket连接缺少userId属性，关闭连接: sessionId={}", session.getId());
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Integer userId = getUserId(session);
        if (userId == null) {
            return;
        }

        try {
            Map<String, Object> msgMap = objectMapper.readValue(message.getPayload(), Map.class);
            String type = (String) msgMap.get("type");

            if (WsMessage.TYPE_PING.equals(type)) {
                String pong = objectMapper.writeValueAsString(WsMessage.pong());
                synchronized (session) {
                    session.sendMessage(new TextMessage(pong));
                }
            }
        } catch (Exception e) {
            log.warn("WebSocket消息处理异常: userId={}, error={}", userId, e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer userId = getUserId(session);
        if (userId != null) {
            sessionManager.removeSession(userId, session);
            log.info("WebSocket连接关闭: userId={}, sessionId={}, status={}", userId, session.getId(), status);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Integer userId = getUserId(session);
        log.error("WebSocket传输错误: userId={}, error={}", userId, exception.getMessage());

        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }

        if (userId != null) {
            sessionManager.removeSession(userId, session);
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    private Integer getUserId(WebSocketSession session) {
        Object userId = session.getAttributes().get(WebSocketHandshakeInterceptor.ATTR_USER_ID);
        return userId != null ? (Integer) userId : null;
    }
}
