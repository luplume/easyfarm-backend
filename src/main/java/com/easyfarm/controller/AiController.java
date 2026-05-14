package com.easyfarm.controller;

import com.easyfarm.common.Result;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.dto.AiChatReq;
import com.easyfarm.entity.vo.SessionVO;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IAiService;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.ISessionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI客服", description = "AI客服相关API")
public class AiController {

    @Autowired
    private ISessionService sessionService;

    @Autowired
    private IAiService aiService;

    @Autowired
    private IFarmerService farmerService;

    @GetMapping("/service/session")
    @Operation(summary = "获取或创建AI客服会话", description = "获取当前用户与AI客服的会话，不存在则自动创建")
    public Result<SessionVO> getAiServiceSession(
            @RequestParam(required = false) String currentIdentityType) {
        SessionVO session = sessionService.getOrCreateAiServiceSession(currentIdentityType);
        return Result.success(session);
    }

    @PostMapping("/service/send")
    @Operation(summary = "发送AI客服消息", description = "向AI客服发送消息，AI将自动生成回复")
    public Result<Long> sendAiServiceMessage(@Valid @RequestBody AiChatReq req) {
        Long messageId = sessionService.sendAiServiceMessage(
                req.getContent(), req.getSessionId(), req.getCurrentIdentityType());
        return Result.success(messageId);
    }

    @PostMapping("/farmer/auto-reply")
    @Operation(summary = "手动触发农户AI自动回复", description = "手动触发AI代替农户自动回复消费者")
    public Result<String> triggerFarmerAutoReply(@RequestParam Long sessionId) {
        Integer userId = UserContext.getUserId();
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Farmer::getUserId, userId).select(Farmer::getId);
        Farmer farmer = farmerService.getOne(wrapper);
        if (farmer == null) {
            return Result.fail(201, "当前用户不是农户");
        }
        String reply = aiService.generateFarmerAutoReply(sessionId, farmer.getId());
        if (reply != null) {
            return Result.success(reply);
        }
        return Result.fail(202, "AI回复生成失败");
    }
}
