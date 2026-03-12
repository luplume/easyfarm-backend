package com.easyfarm.controller;

import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.ConsumerVo;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/consumers")
@Tag(name = "消费者管理", description = "消费者相关的API")
public class ConsumerController {

    @Autowired
    private IConsumerService consumerService;

    @GetMapping
    @Operation(summary = "分页查询消费者列表", description = "分页查询消费者列表接口")
    public Result<IPage<ConsumerVo>> page(@Valid ConsumerQueryReq consumerQueryReq) {
        IPage<ConsumerVo> result = consumerService.getConsumersByPage(consumerQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询消费者信息", description = "根据ID查询消费者详细信息接口")
    public Result<ConsumerVo> getById(
            @Parameter(description = "消费者ID") @PathVariable Integer id) {
        ConsumerVo consumer = consumerService.getConsumerById(id);
        return Result.success(consumer);
    }

    @PostMapping
    @Operation(summary = "新增消费者", description = "新增消费者信息接口")
    public Result<Void> create(@Valid @RequestBody ConsumerCreateReq consumerCreateReq) {
        consumerService.createConsumer(consumerCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新消费者信息", description = "更新消费者信息接口")
    public Result<Void> update(
            @Parameter(description = "消费者ID") @PathVariable Integer id,
            @Valid @RequestBody ConsumerUpdateReq consumerUpdateReq) {
        consumerUpdateReq.setId(id);
        consumerService.updateConsumer(consumerUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除消费者", description = "删除消费者信息接口")
    public Result<Void> delete(
            @Parameter(description = "消费者ID") @PathVariable Integer id) {
        consumerService.deleteConsumer(id);
        return Result.success();
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前用户消费者信息", description = "获取当前登录用户的消费者信息")
    public Result<ConsumerVo> getCurrentConsumer() {
        ConsumerVo consumer = consumerService.getCurrentConsumer();
        return Result.success(consumer);
    }
}
