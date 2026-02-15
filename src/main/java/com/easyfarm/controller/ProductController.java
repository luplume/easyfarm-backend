package com.easyfarm.controller;

import com.easyfarm.entity.Product;
import com.easyfarm.service.IProductService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ProductQueryReq;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/product")
@Tag(name = "商品管理", description = "商品相关的API")
public class ProductController {

    @Autowired
    private IProductService productService;

    @GetMapping("/page")
    @Operation(summary = "分页查询商品列表", description = "分页查询商品列表接口")
    public Result<?> page(@Valid ProductQueryReq productQueryReq) {
        try {
            Page<Product> page = new Page<>(productQueryReq.getCurrent(), productQueryReq.getSize());
            LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.like(StringUtils.hasText(productQueryReq.getProductName()), Product::getProductName, productQueryReq.getProductName())
                    .eq(productQueryReq.getFarmerId() != null, Product::getFarmerId, productQueryReq.getFarmerId())
                    .eq(productQueryReq.getShopId() != null, Product::getShopId, productQueryReq.getShopId())
                    .eq(productQueryReq.getCategoryId() != null, Product::getCategoryId, productQueryReq.getCategoryId())
                    .eq(productQueryReq.getStatus() != null, Product::getStatus, productQueryReq.getStatus())
                    .eq(Product::getIsDeleted, 0)
                    .orderByDesc(Product::getCreatedTime);
            IPage<Product> result = productService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品信息", description = "根据ID查询商品详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            Product product = productService.getById(id);
            if (product != null) {
                return Result.success(product);
            }
            return Result.fail(201, "商品不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品", description = "新增商品信息接口")
    public Result<?> add(@RequestBody Product product) {
        try {
            boolean success = productService.save(product);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品信息", description = "更新商品信息接口")
    public Result<?> update(@RequestBody Product product) {
        try {
            boolean success = productService.updateById(product);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品", description = "删除商品信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = productService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
