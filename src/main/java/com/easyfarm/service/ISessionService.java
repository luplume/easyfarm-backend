package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Session;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.SendMessageReq;
import com.easyfarm.entity.dto.SessionQueryReq;
import com.easyfarm.entity.vo.MessageVO;
import com.easyfarm.entity.vo.SessionVO;

public interface ISessionService extends IService<Session> {

    IPage<SessionVO> getSessionPage(SessionQueryReq queryReq);

    IPage<MessageVO> getMessagePage(Long sessionId, Integer current, Integer size, String currentIdentityType);

    SessionVO getSessionDetail(Long sessionId, String currentIdentityType);

    Long sendMessage(SendMessageReq req) throws BusinessException;

    void markAsRead(Long sessionId, String currentIdentityType);

    Integer getUnreadCount(String currentIdentityType);

    void deleteSession(Long sessionId, String currentIdentityType);

    void recallMessage(Long messageId, String currentIdentityType);

    SessionVO getOrCreateAiServiceSession(String currentIdentityType);

    Long sendAiServiceMessage(String content, Long sessionId, String currentIdentityType);

    void transferToHuman(Long sessionId, String currentIdentityType) throws BusinessException;
}
