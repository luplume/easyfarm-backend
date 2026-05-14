package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.SendMessageReq;
import com.easyfarm.entity.dto.SessionQueryReq;
import com.easyfarm.entity.vo.MessageVO;
import com.easyfarm.entity.vo.SessionVO;
import com.easyfarm.service.ISessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
@Tag(name = "消息管理", description = "消息相关的API")
public class SessionController {

    @Autowired
    private ISessionService sessionService;

    @GetMapping
    @Operation(summary = "获取会话列表", description = "获取当前用户的会话列表")
    public Result<IPage<SessionVO>> getSessionList(@Valid SessionQueryReq queryReq) {
        IPage<SessionVO> result = sessionService.getSessionPage(queryReq);
        return Result.success(result);
    }

    @GetMapping("/{sessionId}/messages")
    @Operation(summary = "获取会话消息列表", description = "获取指定会话的消息列表")
    public Result<IPage<MessageVO>> getMessageList(
            @Parameter(description = "会话ID") @PathVariable Long sessionId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "50") Integer size,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        IPage<MessageVO> result = sessionService.getMessagePage(sessionId, current, size, currentIdentityType);
        return Result.success(result);
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "获取会话详情", description = "获取指定会话的详情信息")
    public Result<SessionVO> getSessionDetail(
            @Parameter(description = "会话ID") @PathVariable Long sessionId,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        SessionVO result = sessionService.getSessionDetail(sessionId, currentIdentityType);
        return Result.success(result);
    }

    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送消息给指定身份")
    public Result<Long> sendMessage(@Valid @RequestBody SendMessageReq req) throws BusinessException {
        Long messageId = sessionService.sendMessage(req);
        return Result.success(messageId);
    }

    @PutMapping("/{sessionId}/read")
    @Operation(summary = "标记已读", description = "将会话中的消息标记为已读")
    public Result<Void> markAsRead(
            @Parameter(description = "会话ID") @PathVariable Long sessionId,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        sessionService.markAsRead(sessionId, currentIdentityType);
        return Result.success();
    }

    @GetMapping("/unread-count")
    @Operation(summary = "获取未读消息数", description = "获取当前用户的未读消息总数")
    public Result<Integer> getUnreadCount(
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        Integer count = sessionService.getUnreadCount(currentIdentityType);
        return Result.success(count);
    }

    @DeleteMapping("/{sessionId}")
    @Operation(summary = "删除会话", description = "删除指定的会话及其消息")
    public Result<Void> deleteSession(
            @Parameter(description = "会话ID") @PathVariable Long sessionId,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        sessionService.deleteSession(sessionId, currentIdentityType);
        return Result.success();
    }

    @PutMapping("/messages/{messageId}/recall")
    @Operation(summary = "撤回消息", description = "撤回指定消息，仅支持撤回2分钟内自己发送的消息")
    public Result<Void> recallMessage(
            @Parameter(description = "消息ID") @PathVariable Long messageId,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) {
        sessionService.recallMessage(messageId, currentIdentityType);
        return Result.success();
    }

    @PostMapping("/{sessionId}/transfer-human")
    @Operation(summary = "转接人工客服", description = "请求转接人工客服，通知对方需要人工处理")
    public Result<Void> transferToHuman(
            @Parameter(description = "会话ID") @PathVariable Long sessionId,
            @Parameter(description = "当前身份类型: CONSUMER/FARMER/ADMIN") @RequestParam(required = false) String currentIdentityType) throws BusinessException {
        sessionService.transferToHuman(sessionId, currentIdentityType);
        return Result.success();
    }
}
