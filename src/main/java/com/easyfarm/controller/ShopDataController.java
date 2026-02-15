package com.easyfarm.controller;

import com.easyfarm.entity.ShopData;
import com.easyfarm.service.IShopDataService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ShopDataQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shop-data")
@Tag(name = "店铺数据管理", description = "店铺数据相关的API")
public class ShopDataController {

    @Autowired
    private IShopDataService shopDataService;

    @GetMapping("/page")
    @Operation(summary = "分页查询店铺数据列表", description = "分页查询店铺数据列表接口")
    public Result<?> page(@Valid ShopDataQueryReq shopDataQueryReq) {
        try {
            Page<ShopData> page = new Page<>(shopDataQueryReq.getCurrent(), shopDataQueryReq.getSize());
            LambdaQueryWrapper<ShopData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(shopDataQueryReq.getShopId() != null, ShopData::getShopId, shopDataQueryReq.getShopId())
                    .orderByDesc(ShopData::getStatDate);
            IPage<ShopData> result = shopDataService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询店铺数据信息", description = "根据ID查询店铺数据详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ShopData shopData = shopDataService.getById(id);
            if (shopData != null) {
                return Result.success(shopData);
            }
            return Result.fail(201, "店铺数据不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增店铺数据", description = "新增店铺数据信息接口")
    public Result<?> add(@RequestBody ShopData shopData) {
        try {
            boolean success = shopDataService.save(shopData);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新店铺数据信息", description = "更新店铺数据信息接口")
    public Result<?> update(@RequestBody ShopData shopData) {
        try {
            boolean success = shopDataService.updateById(shopData);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除店铺数据", description = "删除店铺数据信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = shopDataService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
