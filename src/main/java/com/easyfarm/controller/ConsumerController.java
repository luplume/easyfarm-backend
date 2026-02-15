package com.easyfarm.controller;

import com.easyfarm.entity.Consumer;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ConsumerQueryReq;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/consumer")
@Tag(name = "消费者管理", description = "消费者相关的API")
public class ConsumerController {

    @Autowired
    private IConsumerService consumerService;

    @GetMapping("/page")
    @Operation(summary = "分页查询消费者列表", description = "分页查询消费者列表接口")
    public Result<?> page(@Valid ConsumerQueryReq consumerQueryReq) {
        try {
            Page<Consumer> page = new Page<>(consumerQueryReq.getCurrent(), consumerQueryReq.getSize());
            LambdaQueryWrapper<Consumer> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(consumerQueryReq.getUserId() != null, Consumer::getUserId, consumerQueryReq.getUserId())
                    .like(StringUtils.hasText(consumerQueryReq.getNickname()), Consumer::getNickname, consumerQueryReq.getNickname())
                    .like(StringUtils.hasText(consumerQueryReq.getRealName()), Consumer::getRealName, consumerQueryReq.getRealName())
                    .orderByDesc(Consumer::getCreatedTime);
            IPage<Consumer> result = consumerService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询消费者信息", description = "根据ID查询消费者详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            Consumer consumer = consumerService.getById(id);
            if (consumer != null) {
                return Result.success(consumer);
            }
            return Result.fail(201, "消费者不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增消费者", description = "新增消费者信息接口")
    public Result<?> add(@RequestBody Consumer consumer) {
        try {
            boolean success = consumerService.save(consumer);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新消费者信息", description = "更新消费者信息接口")
    public Result<?> update(@RequestBody Consumer consumer) {
        try {
            boolean success = consumerService.updateById(consumer);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除消费者", description = "删除消费者信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = consumerService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
