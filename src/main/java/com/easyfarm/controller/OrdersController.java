package com.easyfarm.controller;

import com.easyfarm.entity.Orders;
import com.easyfarm.service.IOrdersService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.OrdersQueryReq;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单管理", description = "订单相关的API")
public class OrdersController {

    @Autowired
    private IOrdersService ordersService;

    @GetMapping("/page")
    @Operation(summary = "分页查询订单列表", description = "分页查询订单列表接口")
    public Result<?> page(@Valid OrdersQueryReq ordersQueryReq) {
        try {
            Page<Orders> page = new Page<>(ordersQueryReq.getCurrent(), ordersQueryReq.getSize());
            LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(StringUtils.hasText(ordersQueryReq.getOrderNo()), Orders::getOrderNo, ordersQueryReq.getOrderNo())
                    .eq(ordersQueryReq.getConsumerId() != null, Orders::getConsumerId, ordersQueryReq.getConsumerId())
                    .eq(ordersQueryReq.getStatus() != null, Orders::getStatus, ordersQueryReq.getStatus())
                    .orderByDesc(Orders::getCreatedTime);
            IPage<Orders> result = ordersService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单信息", description = "根据ID查询订单详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            Orders orders = ordersService.getById(id);
            if (orders != null) {
                return Result.success(orders);
            }
            return Result.fail(201, "订单不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增订单", description = "新增订单信息接口")
    public Result<?> add(@RequestBody Orders orders) {
        try {
            boolean success = ordersService.save(orders);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新订单信息", description = "更新订单信息接口")
    public Result<?> update(@RequestBody Orders orders) {
        try {
            boolean success = ordersService.updateById(orders);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除订单", description = "删除订单信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = ordersService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
