package com.easyfarm.controller;

import com.easyfarm.entity.Product;
import com.easyfarm.service.IProductService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import com.easyfarm.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.ProductVO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product")
@Tag(name = "商品管理", description = "商品相关的API")
public class ProductController {

    @Autowired
    private IProductService productService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @Operation(summary = "分页查询商品列表", description = "分页查询商品列表接口")
    public Result<?> page(@Valid ProductQueryReq productQueryReq,
                          @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            Integer userId = null;
            if (authorization != null) {
                String token = authorization.replace("Bearer ", "");
                if (jwtUtils.validateToken(token)) {
                    userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
                }
            }
            IPage<ProductVO> result = productService.getProductPage(productQueryReq, userId);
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
    public Result<?> add(@RequestBody Product product,
                        @RequestHeader("Authorization") String authorization) {
        try {
            Integer userId = null;
            if (authorization != null) {
                String token = authorization.replace("Bearer ", "");
                if (jwtUtils.validateToken(token)) {
                    userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
                }
            }
            boolean success = productService.addProduct(product, userId);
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
