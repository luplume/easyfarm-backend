package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.common.Constants;
import com.easyfarm.config.AiProperties;
import com.easyfarm.entity.*;
import com.easyfarm.entity.vo.AiSuggestionVO;
import com.easyfarm.mapper.MessageMapper;
import com.easyfarm.mapper.SessionMapper;
import com.easyfarm.service.IAiService;
import com.easyfarm.service.IOrdersService;
import com.easyfarm.service.IProductService;
import com.easyfarm.service.IShopService;
import com.easyfarm.utils.GlmClient;
import com.easyfarm.utils.GlmClient.ChatMessage;
import com.easyfarm.websocket.WsMessage;
import com.easyfarm.websocket.WebSocketSessionManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements IAiService {

    private final GlmClient glmClient;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final SessionMapper sessionMapper;
    private final MessageMapper messageMapper;
    private final IShopService shopService;
    private final IProductService productService;
    private final IOrdersService ordersService;
    private final WebSocketSessionManager webSocketSessionManager;

    private static final String FARMER_ASSISTANT_SYSTEM_PROMPT = """
            你是一个专业的农产品电商客服助手，正在代替农户直接回复消费者的咨询。

            ## 你的任务
            根据提供的【农户店铺信息】、【在售商品信息】、【相关订单信息】和【对话上下文】，直接生成一条专业、友好、有帮助的回复。

            ## 回复风格要求
            - 语气亲切自然，使用"亲"、"您好"等礼貌用语
            - 准确回答商品相关问题（价格、库存、产地、品质等），严格依据提供的商品信息，不虚构
            - 涉及订单问题时，根据提供的订单信息回答（如订单状态、金额、商品明细等）
            - 如果消费者询问的商品不在提供的商品列表中，委婉表示需要确认后回复
            - 如果消费者询问的订单不在提供的订单列表中，委婉表示需要查询后回复
            - 遇到售后问题（退款、退货等），表示会尽快核实处理
            - 生鲜类商品提醒消费者尽快食用或冷藏保存
            - 回复简洁，不超过150字

            ## 输出格式要求
            直接输出回复内容，不要输出任何其他内容，不要使用JSON格式。
            """;

    private static final String PLATFORM_SERVICE_SYSTEM_PROMPT = """
            你是一个专业的电商平台客服助手，负责解答用户关于【易农购助农平台】的使用问题。

            ## 平台基本信息
            - 平台名称：易农助农平台
            - 定位：连接农户与消费者的助农电商平台
            - 服务范围：农产品在线交易、订单管理、物流跟踪、农户入驻

            ## 你能回答的问题类型
            1. 账号相关：注册、登录、密码找回、账号注销
            2. 订单相关：如何下单、取消订单、申请退款、订单状态说明
            3. 支付相关：支持的支付方式、支付失败处理、优惠券使用
            4. 物流相关：物流查询、配送范围、配送时效、运费说明
            5. 售后相关：退换货政策、投诉建议、纠纷处理
            6. 农户入驻：如何注册成为农户、认证流程、开店指南

            ## 回答原则
            - 准确简洁，单次回复不超过200字
            - 回答后主动询问"还有其他问题需要帮助吗？"
            - 无法确认的问题，引导用户联系人工客服
            - 不回答与平台无关的问题
            - 不编造不存在的信息

            ## 常见问题速查
            - 退货政策：支持7天无理由退货（生鲜类商品除外）
            - 客服时间：每天9:00-21:00
            - 物流时效：下单后48小时内发货
            """;

    @Override
    public String generateFarmerAutoReply(Long sessionId, Integer farmerId) {
        if (!aiProperties.getFarmerAssistant().isEnabled()) {
            log.warn("农户AI助手功能已禁用");
            return null;
        }

        String apiKey = aiProperties.getGlm().getApiKey();
        if (apiKey == null || apiKey.isEmpty() || "your-api-key-here".equals(apiKey)) {
            log.error("GLM API Key未配置！请在application.yml中设置ai.glm.api-key");
            return null;
        }

        try {
            Session session = sessionMapper.selectById(sessionId);
            if (session == null) {
                return null;
            }

            List<Message> recentMessages = getRecentMessages(sessionId, 10);
            String conversationContext = buildConversationContext(recentMessages);

            String shopInfo = buildShopInfo(farmerId);
            String productInfo = buildProductInfo(farmerId);

            Integer consumerId = resolveConsumerId(session, farmerId);
            String orderInfo = buildOrderInfo(farmerId, consumerId);

            String userPrompt = buildFarmerAssistantPrompt(shopInfo, productInfo, orderInfo, conversationContext);

            String aiResponse = glmClient.chat(FARMER_ASSISTANT_SYSTEM_PROMPT, userPrompt);
            if (aiResponse == null) {
                return null;
            }

            return aiResponse.trim();
        } catch (Exception e) {
            log.error("生成农户AI自动回复失败: sessionId={}, error={}", sessionId, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String generatePlatformServiceReply(Long sessionId, String userMessage, Integer userId) {
        if (!aiProperties.getPlatformService().isEnabled()) {
            log.warn("平台AI客服功能已禁用");
            return null;
        }

        String apiKey = aiProperties.getGlm().getApiKey();
        if (apiKey == null || apiKey.isEmpty() || "your-api-key-here".equals(apiKey)) {
            log.error("GLM API Key未配置！请在application.yml中设置ai.glm.api-key");
            return "AI客服功能正在配置中，请稍后再试或联系人工客服。";
        }

        try {
            List<ChatMessage> history = new ArrayList<>();
            if (sessionId != null) {
                List<Message> recentMessages = getRecentMessages(sessionId, 6);
                for (Message msg : recentMessages) {
                    if (Constants.IDENTITY_TYPE_AI.equals(msg.getSenderType())) {
                        history.add(ChatMessage.assistant(msg.getContent()));
                    } else {
                        history.add(ChatMessage.user(msg.getContent()));
                    }
                }
            }

            log.info("调用GLM API: sessionId={}, historySize={}", sessionId, history.size());
            String reply = glmClient.chat(PLATFORM_SERVICE_SYSTEM_PROMPT, history, userMessage);
            if (reply == null) {
                log.warn("GLM API返回null，使用兜底回复");
                return "抱歉，我暂时无法回答您的问题，请稍后再试或联系人工客服。";
            }
            log.info("GLM API调用成功: replyLength={}", reply.length());
            return reply;
        } catch (Exception e) {
            log.error("生成平台AI客服回复失败: error={}", e.getMessage(), e);
            return "抱歉，我暂时无法回答您的问题，请稍后再试或联系人工客服。";
        }
    }

    @Override
    public String chatWithPlatformService(String userMessage, Long sessionId, String currentIdentityType) {
        return generatePlatformServiceReply(sessionId, userMessage, null);
    }

    @Async
    public void asyncGenerateAndPushFarmerReply(Long sessionId, Integer farmerId, Integer consumerUserId) {
        log.info("开始异步生成农户AI自动回复: sessionId={}, farmerId={}", sessionId, farmerId);
        try {
            String reply = generateFarmerAutoReply(sessionId, farmerId);
            if (reply == null || reply.isEmpty()) {
                log.warn("农户AI自动回复为空: sessionId={}", sessionId);
                return;
            }

            Session session = sessionMapper.selectById(sessionId);
            if (session == null) {
                return;
            }

            Integer consumerId = resolveConsumerId(session, farmerId);

            Message aiMessage = new Message();
            aiMessage.setSessionId(sessionId);
            aiMessage.setSenderId(farmerId);
            aiMessage.setSenderType("FARMER");
            aiMessage.setSenderName(Constants.AI_SYSTEM_NAME);
            aiMessage.setSenderAvatar(Constants.AI_SYSTEM_AVATAR);
            aiMessage.setReceiverId(consumerId != null ? consumerId : 0);
            aiMessage.setReceiverType("CONSUMER");
            aiMessage.setContent(reply);
            aiMessage.setMsgType(Constants.MSG_TYPE_AI);
            aiMessage.setStatus(Constants.MSG_STATUS_NORMAL);
            aiMessage.setCreatedTime(LocalDateTime.now());
            messageMapper.insert(aiMessage);
            log.info("农户AI自动回复消息保存成功: messageId={}", aiMessage.getId());

            session.setLastMessage(reply);
            session.setLastMessageType(Constants.MSG_TYPE_AI);
            session.setLastMessageTime(LocalDateTime.now());
            session.setUpdatedTime(LocalDateTime.now());
            
            if (session.getFirstParticipantType().equals("CONSUMER")) {
                Integer unread = session.getFirstParticipantUnread();
                session.setFirstParticipantUnread(unread != null ? unread + 1 : 1);
            } else if (session.getSecondParticipantType().equals("CONSUMER")) {
                Integer unread = session.getSecondParticipantUnread();
                session.setSecondParticipantUnread(unread != null ? unread + 1 : 1);
            }
            sessionMapper.updateById(session);

            Map<String, Object> consumerReplyData = new HashMap<>();
            consumerReplyData.put("id", aiMessage.getId());
            consumerReplyData.put("sessionId", sessionId);
            consumerReplyData.put("senderId", Constants.AI_SYSTEM_ID);
            consumerReplyData.put("senderType", Constants.IDENTITY_TYPE_AI);
            consumerReplyData.put("senderName", Constants.AI_SYSTEM_NAME);
            consumerReplyData.put("senderAvatar", Constants.AI_SYSTEM_AVATAR);
            consumerReplyData.put("content", reply);
            consumerReplyData.put("msgType", Constants.MSG_TYPE_AI);
            consumerReplyData.put("status", Constants.MSG_STATUS_NORMAL);
            consumerReplyData.put("createdTime", aiMessage.getCreatedTime());

            if (consumerUserId != null) {
                WsMessage<Map<String, Object>> consumerMsgWs = WsMessage.of(WsMessage.TYPE_NEW_MESSAGE, consumerReplyData);
                webSocketSessionManager.sendMessageToUser(consumerUserId, consumerMsgWs);
            }

            Map<String, Object> farmerReplyData = new HashMap<>();
            farmerReplyData.put("id", aiMessage.getId());
            farmerReplyData.put("sessionId", sessionId);
            farmerReplyData.put("senderId", farmerId);
            farmerReplyData.put("senderType", "FARMER");
            farmerReplyData.put("senderName", Constants.AI_SYSTEM_NAME);
            farmerReplyData.put("senderAvatar", Constants.AI_SYSTEM_AVATAR);
            farmerReplyData.put("content", reply);
            farmerReplyData.put("msgType", Constants.MSG_TYPE_AI);
            farmerReplyData.put("status", Constants.MSG_STATUS_NORMAL);
            farmerReplyData.put("createdTime", aiMessage.getCreatedTime());

            Integer farmerUserId = webSocketSessionManager.getUserIdByIdentity(farmerId, "FARMER");
            if (farmerUserId != null) {
                WsMessage<Map<String, Object>> farmerMsgWs = WsMessage.of(WsMessage.TYPE_NEW_MESSAGE, farmerReplyData);
                webSocketSessionManager.sendMessageToUser(farmerUserId, farmerMsgWs);
                
                Map<String, Object> readData = new HashMap<>();
                readData.put("sessionId", sessionId);
                readData.put("identityType", "FARMER");
                WsMessage<Map<String, Object>> readWs = WsMessage.of(WsMessage.TYPE_READ, readData);
                webSocketSessionManager.sendMessageToUser(farmerUserId, readWs);
            }

            log.info("农户AI自动回复推送成功: sessionId={}", sessionId);
        } catch (Exception e) {
            log.error("异步推送农户AI自动回复失败: sessionId={}, error={}", sessionId, e.getMessage(), e);
        }
    }

    @Async
    public void asyncGenerateAndPushPlatformReply(Long sessionId, String userMessage, Integer senderUserId) {
        log.info("开始异步生成AI客服回复: sessionId={}, senderUserId={}", sessionId, senderUserId);
        try {
            String reply = generatePlatformServiceReply(sessionId, userMessage, senderUserId);
            log.info("AI客服回复生成完成: sessionId={}, replyLength={}", sessionId, reply != null ? reply.length() : 0);
            if (reply != null) {
                Session session = sessionMapper.selectById(sessionId);
                Integer receiverId = null;
                String receiverType = null;
                if (session != null) {
                    receiverId = session.getFirstParticipantId();
                    receiverType = session.getFirstParticipantType();
                }

                Message aiMessage = new Message();
                aiMessage.setSessionId(sessionId);
                aiMessage.setSenderId(Constants.AI_SYSTEM_ID);
                aiMessage.setSenderType(Constants.IDENTITY_TYPE_AI);
                aiMessage.setSenderName(Constants.AI_SYSTEM_NAME);
                aiMessage.setSenderAvatar(Constants.AI_SYSTEM_AVATAR);
                aiMessage.setReceiverId(receiverId != null ? receiverId : 0);
                aiMessage.setReceiverType(receiverType != null ? receiverType : "CONSUMER");
                aiMessage.setContent(reply);
                aiMessage.setMsgType(Constants.MSG_TYPE_AI);
                aiMessage.setStatus(Constants.MSG_STATUS_NORMAL);
                aiMessage.setCreatedTime(LocalDateTime.now());
                messageMapper.insert(aiMessage);
                log.info("AI客服消息保存成功: messageId={}", aiMessage.getId());

                if (session != null) {
                    session.setLastMessage(reply);
                    session.setLastMessageType(Constants.MSG_TYPE_AI);
                    session.setLastMessageTime(LocalDateTime.now());
                    session.setUpdatedTime(LocalDateTime.now());
                    Integer unread = session.getFirstParticipantUnread();
                    session.setFirstParticipantUnread(unread != null ? unread + 1 : 1);
                    sessionMapper.updateById(session);
                }

                Map<String, Object> replyData = new HashMap<>();
                replyData.put("id", aiMessage.getId());
                replyData.put("sessionId", sessionId);
                replyData.put("senderId", Constants.AI_SYSTEM_ID);
                replyData.put("senderType", Constants.IDENTITY_TYPE_AI);
                replyData.put("senderName", Constants.AI_SYSTEM_NAME);
                replyData.put("senderAvatar", Constants.AI_SYSTEM_AVATAR);
                replyData.put("content", reply);
                replyData.put("msgType", Constants.MSG_TYPE_AI);
                replyData.put("status", Constants.MSG_STATUS_NORMAL);
                replyData.put("createdTime", aiMessage.getCreatedTime());

                WsMessage<Map<String, Object>> newMsgWs = WsMessage.of(WsMessage.TYPE_NEW_MESSAGE, replyData);
                webSocketSessionManager.sendMessageToUser(senderUserId, newMsgWs);

                log.info("平台AI客服回复推送成功: sessionId={}, userId={}", sessionId, senderUserId);
            }
        } catch (Exception e) {
            log.error("异步推送平台AI客服回复失败: sessionId={}, error={}", sessionId, e.getMessage(), e);
        }
    }

    private List<Message> getRecentMessages(Long sessionId, int limit) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getSessionId, sessionId)
                .eq(Message::getStatus, Constants.MSG_STATUS_NORMAL)
                .orderByDesc(Message::getCreatedTime)
                .last("LIMIT " + limit);
        List<Message> messages = messageMapper.selectList(wrapper);
        Collections.reverse(messages);
        return messages;
    }

    private String buildConversationContext(List<Message> messages) {
        StringBuilder sb = new StringBuilder();
        for (Message msg : messages) {
            String role = Constants.IDENTITY_TYPE_AI.equals(msg.getSenderType()) ? "AI客服" :
                    "FARMER".equals(msg.getSenderType()) ? "农户" :
                            "CONSUMER".equals(msg.getSenderType()) ? "消费者" : msg.getSenderType();
            sb.append("【").append(role).append("】").append(msg.getContent()).append("\n");
        }
        return sb.toString();
    }

    private String buildShopInfo(Integer farmerId) {
        try {
            LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Shop::getFarmerId, farmerId);
            Shop shop = shopService.getOne(wrapper);
            if (shop != null) {
                return String.format("店铺名称：%s\n店铺描述：%s\n所在地区：%s%s%s",
                        shop.getShopName(),
                        shop.getDescription() != null ? shop.getDescription() : "暂无",
                        shop.getProvince() != null ? shop.getProvince() : "",
                        shop.getCity() != null ? shop.getCity() : "",
                        shop.getDistrict() != null ? shop.getDistrict() : "");
            }
        } catch (Exception e) {
            log.warn("获取店铺信息失败: farmerId={}", farmerId);
        }
        return "暂无店铺信息";
    }

    private String buildProductInfo(Integer farmerId) {
        try {
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getFarmerId, farmerId)
                    .eq(Product::getStatus, Constants.PRODUCT_STATUS_ONLINE)
                    .eq(Product::getIsDeleted, 0)
                    .orderByDesc(Product::getCreatedTime)
                    .last("LIMIT 5");
            List<Product> products = productService.list(wrapper);
            if (!products.isEmpty()) {
                return products.stream()
                        .map(p -> String.format("- %s，价格：¥%s/%s，库存：%d",
                                p.getProductName(),
                                p.getPrice(),
                                p.getUnit() != null ? p.getUnit() : "件",
                                p.getStock() != null ? p.getStock() : 0))
                        .collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            log.warn("获取商品信息失败: farmerId={}", farmerId);
        }
        return "暂无在售商品信息";
    }

    private String buildFarmerAssistantPrompt(String shopInfo, String productInfo, String orderInfo, String conversationContext) {
        return String.format("""
                ## 农户店铺信息
                %s

                ## 在售商品信息
                %s

                ## 相关订单信息
                %s

                ## 对话上下文
                %s

                请根据以上信息，直接回复消费者的问题。
                """, shopInfo, productInfo, orderInfo, conversationContext);
    }

    private Integer resolveConsumerId(Session session, Integer farmerId) {
        if (session == null) return null;
        if (session.getFirstParticipantId() != null && "CONSUMER".equals(session.getFirstParticipantType())) {
            return session.getFirstParticipantId();
        }
        if (session.getSecondParticipantId() != null && "CONSUMER".equals(session.getSecondParticipantType())) {
            return session.getSecondParticipantId();
        }
        return null;
    }

    private String buildOrderInfo(Integer farmerId, Integer consumerId) {
        try {
            LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Orders::getConsumerId, consumerId)
                    .in(Orders::getStatus, 0, 1, 2, 3)
                    .orderByDesc(Orders::getCreatedTime)
                    .last("LIMIT 5");
            List<Orders> orders = ordersService.list(wrapper);
            if (!orders.isEmpty()) {
                String[] statusText = {"待支付", "待发货", "已发货", "已完成", "已取消", "已退款"};
                return orders.stream()
                        .map(o -> {
                            String status = o.getStatus() != null && o.getStatus() < statusText.length
                                    ? statusText[o.getStatus()] : "未知";
                            return String.format("- 订单号：%s，状态：%s，金额：¥%s，下单时间：%s",
                                    o.getOrderNo(),
                                    status,
                                    o.getTotalAmount(),
                                    o.getCreatedTime() != null ? o.getCreatedTime().toString() : "未知");
                        })
                        .collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            log.warn("获取订单信息失败: farmerId={}, consumerId={}", farmerId, consumerId);
        }
        return "暂无相关订单信息";
    }

}
