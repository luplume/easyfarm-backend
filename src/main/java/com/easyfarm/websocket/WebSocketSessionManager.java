package com.easyfarm.websocket;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.Consumer;
import com.easyfarm.entity.Farmer;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.service.IFarmerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketSessionManager {

    private final IConsumerService consumerService;
    private final IFarmerService farmerService;
    private final ObjectMapper objectMapper;

    private final Map<Integer, CopyOnWriteArrayList<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    public void addSession(Integer userId, WebSocketSession session) {
        userSessions.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(session);
        log.info("WebSocket连接注册: userId={}, sessionId={}, 当前连接数={}",
                userId, session.getId(), userSessions.get(userId).size());
    }

    public void removeSession(Integer userId, WebSocketSession session) {
        CopyOnWriteArrayList<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                userSessions.remove(userId);
            }
            log.info("WebSocket连接移除: userId={}, sessionId={}, 剩余连接数={}",
                    userId, session.getId(), sessions.size());
        }
    }

    public boolean isUserOnline(Integer userId) {
        CopyOnWriteArrayList<WebSocketSession> sessions = userSessions.get(userId);
        return sessions != null && !sessions.isEmpty();
    }

    public void sendMessageToUser(Integer userId, WsMessage<?> message) {
        CopyOnWriteArrayList<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            log.debug("用户不在线，跳过推送: userId={}", userId);
            return;
        }

        try {
            String payload = objectMapper.writeValueAsString(message);
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(payload));
                    }
                }
            }
            log.debug("WebSocket消息推送成功: userId={}, type={}", userId, message.getType());
        } catch (IOException e) {
            log.error("WebSocket消息推送失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    public void sendMessageToIdentity(Integer identityId, String identityType, WsMessage<?> message) {
        Integer userId = getUserIdByIdentity(identityId, identityType);
        if (userId != null) {
            sendMessageToUser(userId, message);
        }
    }

    public Integer getUserIdByIdentity(Integer identityId, String identityType) {
        if (Constants.IDENTITY_TYPE_AI.equals(identityType)) {
            return null;
        }
        switch (identityType) {
            case "CONSUMER":
                LambdaQueryWrapper<Consumer> consumerWrapper = new LambdaQueryWrapper<>();
                consumerWrapper.eq(Consumer::getId, identityId).select(Consumer::getUserId);
                Consumer consumer = consumerService.getOne(consumerWrapper);
                return consumer != null ? consumer.getUserId() : null;
            case "FARMER":
                LambdaQueryWrapper<Farmer> farmerWrapper = new LambdaQueryWrapper<>();
                farmerWrapper.eq(Farmer::getId, identityId).select(Farmer::getUserId);
                Farmer farmer = farmerService.getOne(farmerWrapper);
                return farmer != null ? farmer.getUserId() : null;
            default:
                return null;
        }
    }

    public int getOnlineUserCount() {
        return userSessions.size();
    }

    public void broadcastToAll(WsMessage<?> message) {
        for (Integer userId : userSessions.keySet()) {
            sendMessageToUser(userId, message);
        }
    }
}
