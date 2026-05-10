package com.easyfarm.controller;

import com.easyfarm.entity.dto.OrderCreateReq;
import com.easyfarm.entity.dto.OrderUpdateReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.service.IOrdersService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrderStatsVO;
import com.easyfarm.entity.vo.OrdersVO;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单管理", description = "订单相关的API")
public class OrdersController {

    @Autowired
    private IOrdersService ordersService;

    @GetMapping
    @Operation(summary = "分页查询订单列表", description = "分页查询订单列表接口")
    public Result<IPage<OrdersVO>> page(@Valid OrdersQueryReq ordersQueryReq) {
        IPage<OrdersVO> result = ordersService.getOrdersPage(ordersQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单信息", description = "根据ID查询订单详细信息接口")
    public Result<OrdersVO> getById(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        OrdersVO ordersVO = ordersService.getOrderDetailById(id);
        return Result.success(ordersVO);
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "查询订单明细", description = "根据订单ID查询订单明细列表接口")
    public Result<List<OrderDetailVO>> getOrderDetails(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        List<OrderDetailVO> details = ordersService.getOrderDetailsByOrderId(id);
        return Result.success(details);
    }

    @GetMapping("/stats")
    @Operation(summary = "获取订单统计", description = "获取各状态订单数量统计接口")
    public Result<OrderStatsVO> getOrderStats() {
        OrderStatsVO stats = ordersService.getOrderStats();
        return Result.success(stats);
    }

    @PostMapping
    @Operation(summary = "新增订单", description = "新增订单信息接口")
    public Result<Integer> create(@Valid @RequestBody OrderCreateReq orderCreateReq) {
        Integer orderId = ordersService.createOrder(orderCreateReq);
        return Result.success(orderId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新订单信息", description = "更新订单信息接口")
    public Result<Void> update(
            @Parameter(description = "订单ID") @PathVariable Integer id,
            @Valid @RequestBody OrderUpdateReq orderUpdateReq) {
        orderUpdateReq.setId(id);
        ordersService.updateOrder(orderUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单", description = "删除订单信息接口")
    public Result<Void> delete(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.deleteOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "取消订单接口")
    public Result<Void> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.cancelOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/ship")
    @Operation(summary = "发货", description = "订单发货接口")
    public Result<Void> shipOrder(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.shipOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel-ship")
    @Operation(summary = "取消发货", description = "取消发货接口")
    public Result<Void> cancelShip(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.cancelShip(id);
        return Result.success();
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认收货", description = "确认收货接口")
    public Result<Void> confirmReceive(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.confirmReceive(id);
        return Result.success();
    }

    @PutMapping("/{id}/pay")
    @Operation(summary = "支付订单", description = "支付订单接口")
    public Result<Void> payOrder(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.payOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/refund")
    @Operation(summary = "申请退款", description = "申请退款接口")
    public Result<Void> refundOrder(
            @Parameter(description = "订单ID") @PathVariable Integer id) {
        ordersService.refundOrder(id);
        return Result.success();
    }
}
