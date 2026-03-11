package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.ProductDataCreateReq;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.dto.ProductDataUpdateReq;
import com.easyfarm.entity.vo.ProductDataVo;
import com.easyfarm.service.IProductDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product-data")
@Tag(name = "商品数据管理", description = "商品数据相关的API")
public class ProductDataController {

    @Autowired
    private IProductDataService productDataService;

    @GetMapping
    @Operation(summary = "分页查询商品数据列表", description = "分页查询商品数据列表接口")
    public Result<IPage<ProductDataVo>> page(@Valid ProductDataQueryReq productDataQueryReq) {
        IPage<ProductDataVo> result = productDataService.getProductDataByPage(productDataQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品数据信息", description = "根据ID查询商品数据详细信息接口")
    public Result<ProductDataVo> getById(
            @Parameter(description = "商品数据ID") @PathVariable Integer id) {
        ProductDataVo productData = productDataService.getProductDataById(id);
        return Result.success(productData);
    }

    @PostMapping
    @Operation(summary = "新增商品数据", description = "新增商品数据信息接口")
    public Result<Void> create(@Valid @RequestBody ProductDataCreateReq productDataCreateReq) {
        productDataService.createProductData(productDataCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品数据信息", description = "更新商品数据信息接口")
    public Result<Void> update(
            @Parameter(description = "商品数据ID") @PathVariable Integer id,
            @Valid @RequestBody ProductDataUpdateReq productDataUpdateReq) {
        productDataUpdateReq.setId(id);
        productDataService.updateProductData(productDataUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品数据", description = "删除商品数据信息接口")
    public Result<Void> delete(
            @Parameter(description = "商品数据ID") @PathVariable Integer id) {
        productDataService.deleteProductData(id);
        return Result.success();
    }
}
