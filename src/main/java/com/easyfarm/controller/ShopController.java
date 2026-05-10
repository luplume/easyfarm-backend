package com.easyfarm.controller;

import com.easyfarm.entity.dto.ShopCreateReq;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.dto.ShopUpdateReq;
import com.easyfarm.entity.vo.ShopStatsVO;
import com.easyfarm.entity.vo.ShopVO;
import com.easyfarm.service.IShopService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shops")
@Tag(name = "店铺管理", description = "店铺相关的API")
public class ShopController {

    @Autowired
    private IShopService shopService;

    @GetMapping
    @Operation(summary = "分页查询店铺列表", description = "分页查询店铺列表接口")
    public Result<IPage<ShopVO>> page(@Valid ShopQueryReq shopQueryReq) {
        IPage<ShopVO> result = shopService.getShopPage(shopQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询店铺信息", description = "根据ID查询店铺详细信息接口")
    public Result<ShopVO> getById(
            @Parameter(description = "店铺ID") @PathVariable Integer id) {
        ShopVO shop = shopService.getShopById(id);
        return Result.success(shop);
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前用户的店铺信息", description = "获取当前登录用户的店铺信息")
    public Result<ShopVO> getCurrentShop() {
        ShopVO shop = shopService.getMyShop();
        return Result.success(shop);
    }

    @GetMapping("/current/stats")
    @Operation(summary = "获取当前用户的店铺数据概览", description = "获取当前登录用户的店铺数据概览")
    public Result<ShopStatsVO> getCurrentShopStats() {
        ShopStatsVO stats = shopService.getMyShopStats();
        return Result.success(stats);
    }

    @PostMapping
    @Operation(summary = "新增店铺", description = "新增店铺信息接口")
    public Result<Void> create(@Valid @RequestBody ShopCreateReq shopCreateReq) {
        shopService.createShop(shopCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新店铺信息", description = "更新店铺信息接口")
    public Result<Void> update(
            @Parameter(description = "店铺ID") @PathVariable Integer id,
            @Valid @RequestBody ShopUpdateReq shopUpdateReq) {
        shopUpdateReq.setId(id);
        shopService.updateShop(shopUpdateReq);
        return Result.success();
    }

    @PutMapping("/status")
    @Operation(summary = "切换店铺状态", description = "切换店铺营业状态接口")
    public Result<Void> toggleStatus(@RequestParam Integer status) {
        shopService.toggleStatus(status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除店铺", description = "删除店铺信息接口")
    public Result<Void> delete(
            @Parameter(description = "店铺ID") @PathVariable Integer id) {
        shopService.deleteShop(id);
        return Result.success();
    }
}
