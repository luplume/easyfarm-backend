package com.easyfarm.controller;

import com.easyfarm.entity.ProductData;
import com.easyfarm.service.IProductDataService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product-data")
@Tag(name = "商品数据管理", description = "商品数据相关的API")
public class ProductDataController {

    @Autowired
    private IProductDataService productDataService;

    @GetMapping("/page")
    @Operation(summary = "分页查询商品数据列表", description = "分页查询商品数据列表接口")
    public Result<?> page(@Valid ProductDataQueryReq productDataQueryReq) {
        try {
            Page<ProductData> page = new Page<>(productDataQueryReq.getCurrent(), productDataQueryReq.getSize());
            LambdaQueryWrapper<ProductData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(productDataQueryReq.getProductId() != null, ProductData::getProductId, productDataQueryReq.getProductId())
                    .orderByDesc(ProductData::getStatDate);
            IPage<ProductData> result = productDataService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品数据信息", description = "根据ID查询商品数据详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ProductData productData = productDataService.getById(id);
            if (productData != null) {
                return Result.success(productData);
            }
            return Result.fail(201, "商品数据不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品数据", description = "新增商品数据信息接口")
    public Result<?> add(@RequestBody ProductData productData) {
        try {
            boolean success = productDataService.save(productData);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品数据信息", description = "更新商品数据信息接口")
    public Result<?> update(@RequestBody ProductData productData) {
        try {
            boolean success = productDataService.updateById(productData);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品数据", description = "删除商品数据信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = productDataService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
