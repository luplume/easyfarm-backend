package com.easyfarm.controller;

import com.easyfarm.entity.OrderDetail;
import com.easyfarm.service.IOrderDetailService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.OrderDetailQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/order-detail")
@Tag(name = "订单明细管理", description = "订单明细相关的API")
public class OrderDetailController {

    @Autowired
    private IOrderDetailService orderDetailService;

    @GetMapping("/page")
    @Operation(summary = "分页查询订单明细列表", description = "分页查询订单明细列表接口")
    public Result<?> page(@Valid OrderDetailQueryReq orderDetailQueryReq) {
        try {
            Page<OrderDetail> page = new Page<>(orderDetailQueryReq.getCurrent(), orderDetailQueryReq.getSize());
            LambdaQueryWrapper<OrderDetail> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(orderDetailQueryReq.getOrderId() != null, OrderDetail::getOrderId, orderDetailQueryReq.getOrderId())
                    .eq(orderDetailQueryReq.getProductId() != null, OrderDetail::getProductId, orderDetailQueryReq.getProductId());
            IPage<OrderDetail> result = orderDetailService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单明细信息", description = "根据ID查询订单明细详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            OrderDetail orderDetail = orderDetailService.getById(id);
            if (orderDetail != null) {
                return Result.success(orderDetail);
            }
            return Result.fail(201, "订单明细不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增订单明细", description = "新增订单明细信息接口")
    public Result<?> add(@RequestBody OrderDetail orderDetail) {
        try {
            boolean success = orderDetailService.save(orderDetail);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新订单明细信息", description = "更新订单明细信息接口")
    public Result<?> update(@RequestBody OrderDetail orderDetail) {
        try {
            boolean success = orderDetailService.updateById(orderDetail);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除订单明细", description = "删除订单明细信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = orderDetailService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
