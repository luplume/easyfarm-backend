package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.ProductData;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.vo.ProductDataVo;
import com.easyfarm.service.IProductDataService;
import io.swagger.v3.oas.annotations.Operation;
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

    @GetMapping("/page")
    @Operation(summary = "分页查询商品数据列表", description = "分页查询商品数据列表接口")
    public Result<IPage<ProductDataVo>> page(@Valid ProductDataQueryReq productDataQueryReq) {
        return Result.success(productDataService.getProductDataByPage(productDataQueryReq));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品数据信息", description = "根据ID查询商品数据详细信息接口")
    public Result<ProductDataVo> getById(@PathVariable Integer id) {
        ProductDataVo productData = productDataService.getProductDataById(id);
        if (productData != null) {
            return Result.success("查询成功", productData);
        }
        return Result.fail(201, "商品数据不存在");
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品数据", description = "新增商品数据信息接口")
    public Result<?> add(@RequestBody ProductData productData) {
        boolean success = productDataService.save(productData);
        if (success) {
            return Result.success("新增成功");
        }
        return Result.fail(201, "新增失败");
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品数据信息", description = "更新商品数据信息接口")
    public Result<?> update(@RequestBody ProductData productData) {
        boolean success = productDataService.updateById(productData);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.fail(201, "更新失败");
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品数据", description = "删除商品数据信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        boolean success = productDataService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.fail(201, "删除失败");
    }
}
