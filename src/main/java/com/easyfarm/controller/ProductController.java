package com.easyfarm.controller;

import com.easyfarm.service.IProductService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.ProductCreateReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.dto.ProductUpdateReq;
import com.easyfarm.entity.vo.ProductVO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
@Tag(name = "商品管理", description = "商品相关的API")
public class ProductController {

    @Autowired
    private IProductService productService;

    @GetMapping
    @Operation(summary = "分页查询商品列表", description = "分页查询商品列表接口")
    public Result<IPage<ProductVO>> page(@Valid ProductQueryReq productQueryReq) {
        IPage<ProductVO> result = productService.getProductPage(productQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品信息", description = "根据ID查询商品详细信息接口")
    public Result<ProductVO> getById(
            @Parameter(description = "商品ID") @PathVariable Integer id) {
        ProductVO product = productService.getProductById(id);
        return Result.success(product);
    }

    @PostMapping
    @Operation(summary = "新增商品", description = "新增商品信息接口")
    public Result<Void> create(@Valid @RequestBody ProductCreateReq productCreateReq) {
        productService.createProduct(productCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品信息", description = "更新商品信息接口")
    public Result<Void> update(
            @Parameter(description = "商品ID") @PathVariable Integer id,
            @Valid @RequestBody ProductUpdateReq productUpdateReq) {
        productUpdateReq.setId(id);
        productService.updateProduct(productUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品", description = "删除商品信息接口")
    public Result<Void> delete(
            @Parameter(description = "商品ID") @PathVariable Integer id) {
        productService.deleteProduct(id);
        return Result.success();
    }
}
