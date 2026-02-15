package com.easyfarm.controller;

import com.easyfarm.entity.ShoppingCart;
import com.easyfarm.service.IShoppingCartService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ShoppingCartQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "购物车管理", description = "购物车相关的API")
public class CartController {

    @Autowired
    private IShoppingCartService shoppingCartService;

    @GetMapping("/page")
    @Operation(summary = "分页查询购物车列表", description = "分页查询购物车列表接口")
    public Result<?> page(@Valid ShoppingCartQueryReq shoppingCartQueryReq) {
        try {
            Page<ShoppingCart> page = new Page<>(shoppingCartQueryReq.getCurrent(), shoppingCartQueryReq.getSize());
            LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(shoppingCartQueryReq.getConsumerId() != null, ShoppingCart::getConsumerId, shoppingCartQueryReq.getConsumerId())
                    .eq(shoppingCartQueryReq.getProductId() != null, ShoppingCart::getProductId, shoppingCartQueryReq.getProductId())
                    .orderByDesc(ShoppingCart::getCreatedTime);
            IPage<ShoppingCart> result = shoppingCartService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询购物车信息", description = "根据ID查询购物车详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ShoppingCart shoppingCart = shoppingCartService.getById(id);
            if (shoppingCart != null) {
                return Result.success(shoppingCart);
            }
            return Result.fail(201, "购物车记录不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增购物车", description = "新增购物车信息接口")
    public Result<?> add(@RequestBody ShoppingCart shoppingCart) {
        try {
            boolean success = shoppingCartService.save(shoppingCart);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新购物车信息", description = "更新购物车信息接口")
    public Result<?> update(@RequestBody ShoppingCart shoppingCart) {
        try {
            boolean success = shoppingCartService.updateById(shoppingCart);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除购物车", description = "删除购物车信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = shoppingCartService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
