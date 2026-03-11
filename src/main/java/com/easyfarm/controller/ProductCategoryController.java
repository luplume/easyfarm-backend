package com.easyfarm.controller;

import com.easyfarm.entity.ProductCategory;
import com.easyfarm.entity.dto.ProductCategoryCreateReq;
import com.easyfarm.entity.dto.ProductCategoryUpdateReq;
import com.easyfarm.entity.vo.ProductCategoryTreeVO;
import com.easyfarm.entity.vo.ProductCategoryVO;
import com.easyfarm.service.IProductCategoryService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.ProductCategoryQueryReq;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/product-categories")
@Tag(name = "商品分类管理", description = "商品分类相关的API")
public class ProductCategoryController {

    @Autowired
    private IProductCategoryService productCategoryService;

    @GetMapping
    @Operation(summary = "分页查询商品分类列表", description = "分页查询商品分类列表接口")
    public Result<IPage<ProductCategoryVO>> page(@Valid ProductCategoryQueryReq productCategoryQueryReq) {
        IPage<ProductCategoryVO> result = productCategoryService.getCategoryPage(productCategoryQueryReq);
        return Result.success(result);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取商品分类树形结构", description = "获取商品分类树形结构接口")
    public Result<List<ProductCategoryTreeVO>> tree() {
        List<ProductCategoryTreeVO> tree = productCategoryService.getCategoryTree();
        return Result.success(tree);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品分类信息", description = "根据ID查询商品分类详细信息接口")
    public Result<ProductCategory> getById(
            @Parameter(description = "分类ID") @PathVariable Integer id) {
        ProductCategory productCategory = productCategoryService.getById(id);
        return Result.success(productCategory);
    }

    @PostMapping
    @Operation(summary = "新增商品分类", description = "新增商品分类信息接口")
    public Result<Void> create(@Valid @RequestBody ProductCategoryCreateReq createReq) {
        productCategoryService.createCategory(createReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品分类信息", description = "更新商品分类信息接口")
    public Result<Void> update(
            @Parameter(description = "分类ID") @PathVariable Integer id,
            @Valid @RequestBody ProductCategoryUpdateReq updateReq) {
        updateReq.setId(id);
        productCategoryService.updateCategory(updateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品分类", description = "删除商品分类信息接口")
    public Result<Void> delete(
            @Parameter(description = "分类ID") @PathVariable Integer id) {
        productCategoryService.deleteCategory(id);
        return Result.success();
    }
}
