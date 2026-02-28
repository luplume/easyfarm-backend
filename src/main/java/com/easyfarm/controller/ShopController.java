package com.easyfarm.controller;

import com.easyfarm.entity.vo.ShopVO;
import com.easyfarm.service.IShopService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import com.easyfarm.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.Shop;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shop")
@Tag(name = "店铺管理", description = "店铺相关的API")
public class ShopController {

    @Autowired
    private IShopService shopService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @Operation(summary = "分页查询店铺列表", description = "分页查询店铺列表接口")
    public Result<?> page(@Valid ShopQueryReq shopQueryReq) {
        try {
            return Result.success(shopService.getShopPage(shopQueryReq));
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询店铺信息", description = "根据ID查询店铺详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ShopVO shop = shopService.getShopById(id);
            if (shop != null) {
                return Result.success(shop);
            }
            return Result.fail(201, "店铺不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/my-shop")
    @Operation(summary = "获取当前用户的店铺信息", description = "获取当前登录用户的店铺信息")
    public Result<?> getMyShop(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            if (!jwtUtils.validateToken(token)) {
                return Result.fail(401, "token无效或已过期");
            }
            Integer userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
            if (userId == null) {
                return Result.fail(401, "token中无用户ID信息");
            }
            return Result.success(shopService.getMyShop(userId));
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增店铺", description = "新增店铺信息接口")
    public Result<?> add(@RequestBody Shop shop) {
        try {
            boolean success = shopService.save(shop);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新店铺", description = "更新店铺信息接口")
    public Result<?> update(@RequestBody Shop shop) {
        try {
            boolean success = shopService.updateById(shop);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除店铺", description = "删除店铺信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = shopService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
