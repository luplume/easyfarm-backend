package com.easyfarm.controller;

import com.easyfarm.entity.ProductCategory;
import com.easyfarm.entity.vo.ProductCategoryTreeVO;
import com.easyfarm.entity.vo.ProductCategoryVO;
import com.easyfarm.service.IProductCategoryService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.ProductCategoryQueryReq;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/product-category")
@Tag(name = "商品分类管理", description = "商品分类相关的API")
public class ProductCategoryController {

    @Autowired
    private IProductCategoryService productCategoryService;

    @GetMapping("/page")
    @Operation(summary = "分页查询商品分类列表", description = "分页查询商品分类列表接口")
    public Result<?> page(@Valid ProductCategoryQueryReq productCategoryQueryReq) {
        try {
            IPage<ProductCategoryVO> result = productCategoryService.getCategoryPage(productCategoryQueryReq);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/tree")
    @Operation(summary = "获取商品分类树形结构", description = "获取商品分类树形结构接口")
    public Result<?> tree() {
        try {
            List<ProductCategoryTreeVO> tree = productCategoryService.getCategoryTree();
            return Result.success(tree);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品分类信息", description = "根据ID查询商品分类详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ProductCategory productCategory = productCategoryService.getById(id);
            if (productCategory != null) {
                return Result.success(productCategory);
            }
            return Result.fail(201, "商品分类不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品分类", description = "新增商品分类信息接口")
    public Result<?> add(@RequestBody ProductCategory productCategory) {
        try {
            boolean success = productCategoryService.addCategory(productCategory);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品分类信息", description = "更新商品分类信息接口")
    public Result<?> update(@RequestBody ProductCategory productCategory) {
        try {
            boolean success = productCategoryService.updateCategory(productCategory);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品分类", description = "删除商品分类信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = productCategoryService.deleteCategory(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
