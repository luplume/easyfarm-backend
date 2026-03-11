package com.easyfarm.controller;

import com.easyfarm.entity.dto.OrderDetailCreateReq;
import com.easyfarm.entity.dto.OrderDetailQueryReq;
import com.easyfarm.entity.dto.OrderDetailUpdateReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.service.IOrderDetailService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/order-details")
@Tag(name = "订单明细管理", description = "订单明细相关的API")
public class OrderDetailController {

    @Autowired
    private IOrderDetailService orderDetailService;

    @GetMapping
    @Operation(summary = "分页查询订单明细列表", description = "分页查询订单明细列表接口")
    public Result<IPage<OrderDetailVO>> page(@Valid OrderDetailQueryReq orderDetailQueryReq) {
        IPage<OrderDetailVO> result = orderDetailService.getOrderDetailsByPage(orderDetailQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单明细信息", description = "根据ID查询订单明细详细信息接口")
    public Result<OrderDetailVO> getById(
            @Parameter(description = "订单明细ID") @PathVariable Integer id) {
        OrderDetailVO orderDetail = orderDetailService.getOrderDetailById(id);
        return Result.success(orderDetail);
    }

    @PostMapping
    @Operation(summary = "新增订单明细", description = "新增订单明细信息接口")
    public Result<Void> create(@Valid @RequestBody OrderDetailCreateReq orderDetailCreateReq) {
        orderDetailService.createOrderDetail(orderDetailCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新订单明细信息", description = "更新订单明细信息接口")
    public Result<Void> update(
            @Parameter(description = "订单明细ID") @PathVariable Integer id,
            @Valid @RequestBody OrderDetailUpdateReq orderDetailUpdateReq) {
        orderDetailUpdateReq.setId(id);
        orderDetailService.updateOrderDetail(orderDetailUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单明细", description = "删除订单明细信息接口")
    public Result<Void> delete(
            @Parameter(description = "订单明细ID") @PathVariable Integer id) {
        orderDetailService.deleteOrderDetail(id);
        return Result.success();
    }
}
