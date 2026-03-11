package com.easyfarm.controller;

import com.easyfarm.entity.dto.ShopDataCreateReq;
import com.easyfarm.entity.dto.ShopDataQueryReq;
import com.easyfarm.entity.dto.ShopDataUpdateReq;
import com.easyfarm.entity.vo.ShopDataVo;
import com.easyfarm.service.IShopDataService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shop-data")
@Tag(name = "店铺数据管理", description = "店铺数据相关的API")
public class ShopDataController {

    @Autowired
    private IShopDataService shopDataService;

    @GetMapping
    @Operation(summary = "分页查询店铺数据列表", description = "分页查询店铺数据列表接口")
    public Result<IPage<ShopDataVo>> page(@Valid ShopDataQueryReq shopDataQueryReq) {
        IPage<ShopDataVo> result = shopDataService.getShopDataByPage(shopDataQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询店铺数据信息", description = "根据ID查询店铺数据详细信息接口")
    public Result<ShopDataVo> getById(
            @Parameter(description = "店铺数据ID") @PathVariable Integer id) {
        ShopDataVo shopData = shopDataService.getShopDataById(id);
        return Result.success(shopData);
    }

    @PostMapping
    @Operation(summary = "新增店铺数据", description = "新增店铺数据信息接口")
    public Result<Void> create(@Valid @RequestBody ShopDataCreateReq shopDataCreateReq) {
        shopDataService.createShopData(shopDataCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新店铺数据信息", description = "更新店铺数据信息接口")
    public Result<Void> update(
            @Parameter(description = "店铺数据ID") @PathVariable Integer id,
            @Valid @RequestBody ShopDataUpdateReq shopDataUpdateReq) {
        shopDataUpdateReq.setId(id);
        shopDataService.updateShopData(shopDataUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除店铺数据", description = "删除店铺数据信息接口")
    public Result<Void> delete(
            @Parameter(description = "店铺数据ID") @PathVariable Integer id) {
        shopDataService.deleteShopData(id);
        return Result.success();
    }
}
