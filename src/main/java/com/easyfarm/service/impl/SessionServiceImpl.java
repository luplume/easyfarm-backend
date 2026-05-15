package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.*;
import com.easyfarm.entity.dto.SendMessageReq;
import com.easyfarm.entity.dto.SessionQueryReq;
import com.easyfarm.entity.vo.MessageVO;
import com.easyfarm.entity.vo.SessionVO;
import com.easyfarm.mapper.MessageMapper;
import com.easyfarm.mapper.SessionMapper;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.ISessionService;
import com.easyfarm.service.IShopService;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.service.IAiService;
import com.easyfarm.websocket.WsMessage;
import com.easyfarm.websocket.WebSocketSessionManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements ISessionService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private IConsumerService consumerService;

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private IShopService shopService;

    @Autowired
    private WebSocketSessionManager webSocketSessionManager;

    @Autowired
    private IAiService aiService;

    @Override
    public IPage<SessionVO> getSessionPage(SessionQueryReq queryReq) {
        Integer userId = UserContext.getUserId();
        String identityType = queryReq.getCurrentIdentityType();
        
        if (identityType == null || identityType.isEmpty()) {
            identityType = determineCurrentIdentityType(userId);
        }
        
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }
        
        Page<SessionVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        IPage<SessionVO> result = baseMapper.selectSessionPage(page, identityId, identityType);
        
        for (SessionVO vo : result.getRecords()) {
            fillTargetInfo(vo);
        }
        
        return result;
    }

    @Override
    public IPage<MessageVO> getMessagePage(Long sessionId, Integer current, Integer size, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty()) 
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        
        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }
        
        Session session = getById(sessionId);
        if (session == null) {
            throw new BusinessException(201, "会话不存在");
        }
        
        boolean isParticipant = isParticipant(session, identityId, identityType);
        if (!isParticipant) {
            throw new BusinessException(201, "无权访问此会话");
        }
        
        Page<MessageVO> page = new Page<>(current, size);
        return messageMapper.selectMessagePage(page, sessionId, identityId, identityType);
    }

    @Override
    public SessionVO getSessionDetail(Long sessionId, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty()) 
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        
        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }
        
        SessionVO vo = baseMapper.selectSessionDetail(sessionId, identityId, identityType);
        if (vo != null) {
            fillTargetInfo(vo);
        }
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendMessage(SendMessageReq req) throws BusinessException {
        Integer userId = UserContext.getUserId();
        String senderType = req.getSenderType();
        final String finalSenderType = (senderType != null && !senderType.isEmpty()) 
            ? senderType : determineCurrentIdentityType(userId);
        Integer senderId = getIdentityIdByUserIdAndType(userId, finalSenderType);
        
        if (senderId == null) {
            throw new BusinessException(201, "发送方身份不存在");
        }
        
        if (senderId.equals(req.getReceiverId()) && finalSenderType.equals(req.getReceiverType())) {
            throw new BusinessException(201, "不能给自己发送消息");
        }
        
        String senderName = getIdentityName(senderId, finalSenderType);
        String senderAvatar = getIdentityAvatar(senderId, finalSenderType);
        
        Session session = findOrCreateSession(senderId, finalSenderType, req.getReceiverId(), req.getReceiverType());
        
        Message message = new Message();
        message.setSessionId(session.getId());
        message.setSenderId(senderId);
        message.setSenderType(finalSenderType);
        message.setSenderName(senderName);
        message.setSenderAvatar(senderAvatar);
        message.setReceiverId(req.getReceiverId());
        message.setReceiverType(req.getReceiverType());
        message.setContent(req.getContent());
        message.setMsgType(req.getMsgType() != null ? req.getMsgType() : 1);
        message.setExtraData(req.getExtraData());
        message.setStatus(1);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
        
        updateSessionLastMessage(session, req.getContent(), req.getMsgType() != null ? req.getMsgType() : 1, senderId, finalSenderType);

        pushNewMessage(message, userId);

        triggerFarmerAiAssistant(message, session, finalSenderType, req.getReceiverType(), req.getReceiverId());

        return message.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long sessionId, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty()) 
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        
        if (identityId == null) {
            return;
        }
        
        Session session = getById(sessionId);
        if (session == null) {
            return;
        }
        
        LambdaUpdateWrapper<Session> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Session::getId, sessionId);
        
        boolean isFirst = session.getFirstParticipantId() != null 
            && session.getFirstParticipantId().equals(identityId) 
            && identityType.equals(session.getFirstParticipantType());
        boolean isSecond = session.getSecondParticipantId() != null 
            && session.getSecondParticipantId().equals(identityId) 
            && identityType.equals(session.getSecondParticipantType());
        
        if (isFirst) {
            updateWrapper.set(Session::getFirstParticipantUnread, 0);
        }
        if (isSecond) {
            updateWrapper.set(Session::getSecondParticipantUnread, 0);
        }
        
        if (isFirst || isSecond) {
            update(updateWrapper);
            pushReadNotification(sessionId, userId, identityType);
        }
    }

    private void pushReadNotification(Long sessionId, Integer userId, String identityType) {
        try {
            Map<String, Object> readData = new HashMap<>();
            readData.put("sessionId", sessionId);
            readData.put("identityType", identityType);
            
            WsMessage<Map<String, Object>> wsMessage = WsMessage.of(WsMessage.TYPE_READ, readData);
            webSocketSessionManager.sendMessageToUser(userId, wsMessage);
        } catch (Exception e) {
            log.error("WebSocket推送已读通知失败: {}", e.getMessage());
        }
    }

    @Override
    public Integer getUnreadCount(String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty()) 
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        
        if (identityId == null) {
            return 0;
        }
        
        LambdaQueryWrapper<Session> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .eq(Session::getFirstParticipantId, identityId)
            .eq(Session::getFirstParticipantType, identityType)
            .gt(Session::getFirstParticipantUnread, 0)
        ).or(w -> w
            .eq(Session::getSecondParticipantId, identityId)
            .eq(Session::getSecondParticipantType, identityType)
            .gt(Session::getSecondParticipantUnread, 0)
        );
        
        List<Session> sessions = list(wrapper);
        int totalUnread = 0;
        
        for (Session s : sessions) {
            if (s.getFirstParticipantId().equals(identityId) && 
                s.getFirstParticipantType().equals(identityType)) {
                totalUnread += s.getFirstParticipantUnread() != null ? s.getFirstParticipantUnread() : 0;
            } else if (s.getSecondParticipantId().equals(identityId) && 
                       s.getSecondParticipantType().equals(identityType)) {
                totalUnread += s.getSecondParticipantUnread() != null ? s.getSecondParticipantUnread() : 0;
            }
        }
        
        return totalUnread;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty()) 
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);
        
        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }
        
        Session session = getById(sessionId);
        if (session == null) {
            throw new BusinessException(201, "会话不存在");
        }
        
        boolean isParticipant = isParticipant(session, identityId, identityType);
        if (!isParticipant) {
            throw new BusinessException(201, "无权删除此会话");
        }
        
        removeById(sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallMessage(Long messageId, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty())
            ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);

        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }

        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(201, "消息不存在");
        }

        if (!message.getSenderId().equals(identityId) || !message.getSenderType().equals(identityType)) {
            throw new BusinessException(201, "只能撤回自己发送的消息");
        }

        if (message.getStatus() != null && message.getStatus().equals(Constants.MSG_STATUS_RECALLED)) {
            throw new BusinessException(201, "消息已撤回");
        }

        LocalDateTime createdTime = message.getCreatedTime();
        if (createdTime != null && createdTime.plusMinutes(2).isBefore(LocalDateTime.now())) {
            throw new BusinessException(201, "只能撤回2分钟内的消息");
        }

        LambdaUpdateWrapper<Message> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Message::getId, messageId)
                .set(Message::getStatus, Constants.MSG_STATUS_RECALLED)
                .set(Message::getContent, "消息已撤回");
        messageMapper.update(null, updateWrapper);

        pushRecallMessage(message, userId);
    }

    private String determineCurrentIdentityType(Integer userId) {
        List<Integer> roleIds = getUserRoleIds(userId);
        
        if (roleIds.contains(Constants.ROLE_FARMER_ID)) {
            return Constants.ROLE_FARMER_CODE;
        }
        if (roleIds.contains(Constants.ROLE_CONSUMER_ID)) {
            return Constants.ROLE_CONSUMER_CODE;
        }
        if (roleIds.contains(Constants.ROLE_ADMIN_ID)) {
            return Constants.ROLE_ADMIN_CODE;
        }
        
        throw new BusinessException(201, "用户没有任何角色身份");
    }

    private List<Integer> getUserRoleIds(Integer userId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
               .select(UserRole::getRoleId);
        return userRoleService.list(wrapper)
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    private Integer getIdentityIdByUserIdAndType(Integer userId, String identityType) {
        switch (identityType) {
            case "CONSUMER":
                LambdaQueryWrapper<Consumer> consumerWrapper = new LambdaQueryWrapper<>();
                consumerWrapper.eq(Consumer::getUserId, userId).select(Consumer::getId);
                Consumer consumer = consumerService.getOne(consumerWrapper);
                return consumer != null ? consumer.getId() : null;
            case "FARMER":
                LambdaQueryWrapper<Farmer> farmerWrapper = new LambdaQueryWrapper<>();
                farmerWrapper.eq(Farmer::getUserId, userId).select(Farmer::getId);
                Farmer farmer = farmerService.getOne(farmerWrapper);
                return farmer != null ? farmer.getId() : null;
            default:
                return null;
        }
    }

    private String getIdentityName(Integer identityId, String identityType) {
        switch (identityType) {
            case "CONSUMER":
                Consumer consumer = consumerService.getById(identityId);
                return consumer != null ? consumer.getRealName() : "消费者";
            case "FARMER":
                Farmer farmer = farmerService.getById(identityId);
                if (farmer != null) {
                    LambdaQueryWrapper<Shop> shopWrapper = new LambdaQueryWrapper<>();
                    shopWrapper.eq(Shop::getFarmerId, identityId).select(Shop::getShopName);
                    Shop shop = shopService.getOne(shopWrapper);
                    if (shop != null && shop.getShopName() != null) {
                        return shop.getShopName();
                    }
                    return farmer.getRealName();
                }
                return "农户";
            case Constants.IDENTITY_TYPE_AI:
                return Constants.AI_SYSTEM_NAME;
            default:
                return "用户";
        }
    }

    private String getIdentityAvatar(Integer identityId, String identityType) {
        switch (identityType) {
            case "CONSUMER":
                Consumer consumer = consumerService.getById(identityId);
                if (consumer != null) {
                    Integer userId = consumer.getUserId();
                    User user = userMapper.selectOne(
                        new LambdaQueryWrapper<User>().eq(User::getId, userId).select(User::getAvatar)
                    );
                    return user != null ? user.getAvatar() : null;
                }
                return null;
            case "FARMER":
                Farmer farmer = farmerService.getById(identityId);
                if (farmer != null) {
                    LambdaQueryWrapper<Shop> shopWrapper = new LambdaQueryWrapper<>();
                    shopWrapper.eq(Shop::getFarmerId, identityId).select(Shop::getAvatar);
                    Shop shop = shopService.getOne(shopWrapper);
                    if (shop != null && shop.getAvatar() != null) {
                        return shop.getAvatar();
                    }
                    Integer userId = farmer.getUserId();
                    User user = userMapper.selectOne(
                        new LambdaQueryWrapper<User>().eq(User::getId, userId).select(User::getAvatar)
                    );
                    return user != null ? user.getAvatar() : null;
                }
                return null;
            case Constants.IDENTITY_TYPE_AI:
                return null;
            default:
                return null;
        }
    }

    private void fillTargetInfo(SessionVO vo) {
        if ("FARMER".equals(vo.getTargetType())) {
            LambdaQueryWrapper<Shop> shopWrapper = new LambdaQueryWrapper<>();
            shopWrapper.eq(Shop::getFarmerId, vo.getTargetId()).select(Shop::getShopName, Shop::getAvatar);
            Shop shop = shopService.getOne(shopWrapper);
            if (shop != null) {
                vo.setTargetName(shop.getShopName() != null ? shop.getShopName() : getIdentityName(vo.getTargetId(), vo.getTargetType()));
                vo.setTargetAvatar(shop.getAvatar() != null ? shop.getAvatar() : getIdentityAvatar(vo.getTargetId(), vo.getTargetType()));
                return;
            }
        }
        String targetName = getIdentityName(vo.getTargetId(), vo.getTargetType());
        String targetAvatar = getIdentityAvatar(vo.getTargetId(), vo.getTargetType());
        vo.setTargetName(targetName);
        vo.setTargetAvatar(targetAvatar);
    }

    private Session findOrCreateSession(Integer senderId, String senderType, 
                                         Integer receiverId, String receiverType) {
        LambdaQueryWrapper<Session> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .eq(Session::getFirstParticipantId, senderId)
            .eq(Session::getFirstParticipantType, senderType)
            .eq(Session::getSecondParticipantId, receiverId)
            .eq(Session::getSecondParticipantType, receiverType)
        ).or(w -> w
            .eq(Session::getFirstParticipantId, receiverId)
            .eq(Session::getFirstParticipantType, receiverType)
            .eq(Session::getSecondParticipantId, senderId)
            .eq(Session::getSecondParticipantType, senderType)
        );
        
        Session session = getOne(wrapper);
        
        if (session == null) {
            session = new Session();
            session.setFirstParticipantId(senderId);
            session.setFirstParticipantType(senderType);
            session.setSecondParticipantId(receiverId);
            session.setSecondParticipantType(receiverType);
            session.setFirstParticipantUnread(0);
            session.setSecondParticipantUnread(0);
            session.setCreatedTime(LocalDateTime.now());
            session.setUpdatedTime(LocalDateTime.now());
            save(session);
        }
        
        return session;
    }

    private void updateSessionLastMessage(Session session, String content, Integer msgType,
                                          Integer senderId, String senderType) {
        session.setLastMessage(content);
        session.setLastMessageType(msgType);
        session.setLastMessageTime(LocalDateTime.now());
        session.setUpdatedTime(LocalDateTime.now());
        
        if (session.getFirstParticipantId().equals(senderId) && 
            session.getFirstParticipantType().equals(senderType)) {
            Integer unread = session.getSecondParticipantUnread();
            session.setSecondParticipantUnread(unread != null ? unread + 1 : 1);
        } else {
            Integer unread = session.getFirstParticipantUnread();
            session.setFirstParticipantUnread(unread != null ? unread + 1 : 1);
        }
        
        updateById(session);
    }

    private boolean isParticipant(Session session, Integer identityId, String identityType) {
        return (session.getFirstParticipantId().equals(identityId) && 
                session.getFirstParticipantType().equals(identityType)) ||
               (session.getSecondParticipantId().equals(identityId) && 
                session.getSecondParticipantType().equals(identityType));
    }

    private void pushNewMessage(Message message, Integer senderUserId) {
        try {
            Map<String, Object> msgData = new HashMap<>();
            msgData.put("id", message.getId());
            msgData.put("sessionId", message.getSessionId());
            msgData.put("senderId", message.getSenderId());
            msgData.put("senderType", message.getSenderType());
            msgData.put("senderName", message.getSenderName());
            msgData.put("senderAvatar", message.getSenderAvatar());
            msgData.put("receiverId", message.getReceiverId());
            msgData.put("receiverType", message.getReceiverType());
            msgData.put("content", message.getContent());
            msgData.put("msgType", message.getMsgType());
            msgData.put("extraData", message.getExtraData());
            msgData.put("status", message.getStatus());
            msgData.put("createdTime", message.getCreatedTime());

            WsMessage<Map<String, Object>> wsMessage = WsMessage.of(WsMessage.TYPE_NEW_MESSAGE, msgData);

            Integer receiverUserId = webSocketSessionManager.getUserIdByIdentity(
                    message.getReceiverId(), message.getReceiverType());

            if (receiverUserId != null) {
                webSocketSessionManager.sendMessageToUser(receiverUserId, wsMessage);
            }

            if (!senderUserId.equals(receiverUserId)) {
                webSocketSessionManager.sendMessageToUser(senderUserId, wsMessage);
            }
        } catch (Exception e) {
            log.error("WebSocket推送新消息失败: {}", e.getMessage());
        }
    }

    private void pushRecallMessage(Message message, Integer senderUserId) {
        try {
            Map<String, Object> recallData = new HashMap<>();
            recallData.put("messageId", message.getId());
            recallData.put("sessionId", message.getSessionId());
            recallData.put("senderId", message.getSenderId());
            recallData.put("senderType", message.getSenderType());

            WsMessage<Map<String, Object>> wsMessage = WsMessage.of(WsMessage.TYPE_RECALL, recallData);

            Integer receiverUserId = webSocketSessionManager.getUserIdByIdentity(
                    message.getReceiverId(), message.getReceiverType());

            if (receiverUserId != null) {
                webSocketSessionManager.sendMessageToUser(receiverUserId, wsMessage);
            }

            if (!senderUserId.equals(receiverUserId)) {
                webSocketSessionManager.sendMessageToUser(senderUserId, wsMessage);
            }
        } catch (Exception e) {
            log.error("WebSocket推送撤回消息失败: {}", e.getMessage());
        }
    }

    private void triggerFarmerAiAssistant(Message message, Session session,
                                           String senderType, String receiverType, Integer receiverId) {
        log.info("触发AI助手检查: senderType={}, receiverType={}, receiverId={}", senderType, receiverType, receiverId);

        if (Constants.IDENTITY_TYPE_AI.equals(receiverType)) {
            Integer userId = UserContext.getUserId();
            log.info("触发平台AI客服: sessionId={}, userId={}", session.getId(), userId);
            aiService.asyncGenerateAndPushPlatformReply(session.getId(), message.getContent(), userId);
            return;
        }

        if (!"FARMER".equals(receiverType)) {
            log.debug("非FARMER接收方，跳过AI助手: receiverType={}", receiverType);
            return;
        }
        if ("FARMER".equals(senderType)) {
            return;
        }

        try {
            Integer consumerUserId = webSocketSessionManager.getUserIdByIdentity(
                    session.getFirstParticipantType().equals("CONSUMER") ? session.getFirstParticipantId() : session.getSecondParticipantId(),
                    "CONSUMER");

            log.info("触发农户AI自动回复: sessionId={}, farmerId={}", session.getId(), receiverId);
            aiService.asyncGenerateAndPushFarmerReply(session.getId(), receiverId, consumerUserId);
        } catch (Exception e) {
            log.error("触发农户AI自动回复失败: sessionId={}, error={}", session.getId(), e.getMessage());
        }
    }

    @Override
    public SessionVO getOrCreateAiServiceSession(String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty())
                ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);

        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }

        Session session = findOrCreateSession(identityId, identityType,
                Constants.AI_SYSTEM_ID, Constants.IDENTITY_TYPE_AI);

        SessionVO vo = new SessionVO();
        vo.setId(session.getId());
        vo.setTargetId(Constants.AI_SYSTEM_ID);
        vo.setTargetType(Constants.IDENTITY_TYPE_AI);
        vo.setTargetName(Constants.AI_SYSTEM_NAME);
        vo.setTargetAvatar("");
        vo.setLastMessage(session.getLastMessage());
        vo.setLastMessageType(session.getLastMessageType());
        vo.setLastMessageTime(session.getLastMessageTime());
        vo.setUnreadCount(0);
        vo.setCreatedTime(session.getCreatedTime());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendAiServiceMessage(String content, Long sessionId, String currentIdentityType) {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty())
                ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer senderId = getIdentityIdByUserIdAndType(userId, identityType);

        if (senderId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }

        Session session;
        if (sessionId != null) {
            session = getById(sessionId);
        } else {
            session = findOrCreateSession(senderId, identityType,
                    Constants.AI_SYSTEM_ID, Constants.IDENTITY_TYPE_AI);
        }

        if (session == null) {
            throw new BusinessException(201, "会话不存在");
        }

        String senderName = getIdentityName(senderId, identityType);
        String senderAvatar = getIdentityAvatar(senderId, identityType);

        Message message = new Message();
        message.setSessionId(session.getId());
        message.setSenderId(senderId);
        message.setSenderType(identityType);
        message.setSenderName(senderName);
        message.setSenderAvatar(senderAvatar);
        message.setReceiverId(Constants.AI_SYSTEM_ID);
        message.setReceiverType(Constants.IDENTITY_TYPE_AI);
        message.setContent(content);
        message.setMsgType(Constants.MSG_TYPE_TEXT);
        message.setStatus(Constants.MSG_STATUS_NORMAL);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);

        updateSessionLastMessage(session, content, Constants.MSG_TYPE_TEXT, senderId, identityType);

        pushNewMessage(message, userId);

        aiService.asyncGenerateAndPushPlatformReply(session.getId(), content, userId);

        return message.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferToHuman(Long sessionId, String currentIdentityType) throws BusinessException {
        Integer userId = UserContext.getUserId();
        final String identityType = (currentIdentityType != null && !currentIdentityType.isEmpty())
                ? currentIdentityType : determineCurrentIdentityType(userId);
        Integer identityId = getIdentityIdByUserIdAndType(userId, identityType);

        if (identityId == null) {
            throw new BusinessException(201, "当前身份不存在");
        }

        Session session = getById(sessionId);
        if (session == null) {
            throw new BusinessException(201, "会话不存在");
        }

        if (!isParticipant(session, identityId, identityType)) {
            throw new BusinessException(201, "无权操作此会话");
        }

        String senderName = getIdentityName(identityId, identityType);

        Integer receiverId;
        String receiverType;
        if (session.getFirstParticipantId().equals(identityId) && session.getFirstParticipantType().equals(identityType)) {
            receiverId = session.getSecondParticipantId();
            receiverType = session.getSecondParticipantType();
        } else {
            receiverId = session.getFirstParticipantId();
            receiverType = session.getFirstParticipantType();
        }

        String transferContent = "消费者请求转接人工客服，请尽快处理";
        if ("FARMER".equals(identityType)) {
            transferContent = "农户请求转接人工客服，请尽快处理";
        }

        Message message = new Message();
        message.setSessionId(session.getId());
        message.setSenderId(identityId);
        message.setSenderType(identityType);
        message.setSenderName(senderName);
        message.setSenderAvatar(getIdentityAvatar(identityId, identityType));
        message.setReceiverId(receiverId);
        message.setReceiverType(receiverType);
        message.setContent(transferContent);
        message.setMsgType(Constants.MSG_TYPE_TRANSFER);
        message.setExtraData("{\"transfer\":true}");
        message.setStatus(1);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);

        updateSessionLastMessage(session, transferContent, Constants.MSG_TYPE_TRANSFER, identityId, identityType);

        pushNewMessage(message, userId);
    }
}
