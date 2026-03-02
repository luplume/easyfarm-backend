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
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrdersVO;
import jakarta.validation.Valid;

import java.util.List;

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
            IPage<OrdersVO> result = ordersService.getOrdersPage(ordersQueryReq);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询订单信息", description = "根据ID查询订单详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            OrdersVO ordersVO = ordersService.getOrderDetailById(id);
            if (ordersVO != null) {
                return Result.success(ordersVO);
            }
            return Result.fail(201, "订单不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "查询订单明细", description = "根据订单ID查询订单明细列表接口")
    public Result<?> getOrderDetails(@PathVariable Integer id) {
        try {
            List<OrderDetailVO> details = ordersService.getOrderDetailsByOrderId(id);
            return Result.success(details);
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

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "取消订单接口")
    public Result<?> cancelOrder(@PathVariable Integer id) {
        try {
            ordersService.cancelOrder(id);
            return Result.success("订单已取消");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/{id}/ship")
    @Operation(summary = "发货", description = "订单发货接口")
    public Result<?> shipOrder(@PathVariable Integer id) {
        try {
            ordersService.shipOrder(id);
            return Result.success("发货成功");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel-ship")
    @Operation(summary = "取消发货", description = "取消发货接口")
    public Result<?> cancelShip(@PathVariable Integer id) {
        try {
            ordersService.cancelShip(id);
            return Result.success("已取消发货");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认收货", description = "确认收货接口")
    public Result<?> confirmReceive(@PathVariable Integer id) {
        try {
            ordersService.confirmReceive(id);
            return Result.success("已确认收货");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
