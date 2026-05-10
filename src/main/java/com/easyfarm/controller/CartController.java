package com.easyfarm.controller;

import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.CartVo;
import com.easyfarm.service.ICartService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/carts")
@Tag(name = "购物车管理", description = "购物车相关的API")
public class CartController {

    @Autowired
    private ICartService cartService;

    @GetMapping
    @Operation(summary = "分页查询购物车列表", description = "分页查询购物车列表接口")
    public Result<IPage<CartVo>> page(@Valid CartQueryReq cartQueryReq) {
        IPage<CartVo> result = cartService.getCartsByPage(cartQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询购物车信息", description = "根据ID查询购物车详细信息接口")
    public Result<CartVo> getById(
            @Parameter(description = "购物车ID") @PathVariable Integer id) {
        CartVo cart = cartService.getCartById(id);
        return Result.success(cart);
    }

    @PostMapping
    @Operation(summary = "新增购物车", description = "新增购物车信息接口")
    public Result<Void> create(@Valid @RequestBody CartCreateReq cartCreateReq) {
        cartService.createCart(cartCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新购物车信息", description = "更新购物车信息接口")
    public Result<Void> update(
            @Parameter(description = "购物车ID") @PathVariable Integer id,
            @Valid @RequestBody CartUpdateReq cartUpdateReq) {
        cartUpdateReq.setId(id);
        cartService.updateCart(cartUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车", description = "删除购物车信息接口")
    public Result<Void> delete(
            @Parameter(description = "购物车ID") @PathVariable Integer id) {
        cartService.deleteCart(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除购物车", description = "批量删除购物车信息接口")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        cartService.deleteBatch(ids);
        return Result.success();
    }
}
