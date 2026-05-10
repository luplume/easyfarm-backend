package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.FarmerAuthReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.FarmerApplyProgressVO;
import com.easyfarm.entity.vo.FarmerProfileVO;
import com.easyfarm.entity.vo.FarmerVo;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.entity.vo.ProductVO;
import com.easyfarm.service.IFarmerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farmer/profile")
@Tag(name = "农户个人中心", description = "农户个人中心相关API")
public class FarmerProfileController {

    @Autowired
    private IFarmerProfileService farmerProfileService;

    @GetMapping
    @Operation(summary = "获取个人中心首页数据", description = "获取农户个人中心首页综合数据")
    public Result<FarmerProfileVO> getProfile() {
        FarmerProfileVO profile = farmerProfileService.getProfile();
        return Result.success(profile);
    }

    @GetMapping("/farmer-info")
    @Operation(summary = "获取农户认证信息", description = "获取当前用户的农户认证详细信息")
    public Result<FarmerVo> getFarmerInfo() {
        FarmerVo farmerVo = farmerProfileService.getFarmerInfo();
        return Result.success(farmerVo);
    }

    @PostMapping("/farmer-auth")
    @Operation(summary = "申请农户认证", description = "提交农户认证申请")
    public Result<Void> applyFarmerAuth(@Valid @RequestBody FarmerAuthReq farmerAuthReq) {
        farmerProfileService.updateFarmerAuth(farmerAuthReq);
        return Result.success();
    }

    @GetMapping("/orders")
    @Operation(summary = "获取我的订单列表", description = "分页查询农户作为卖家的订单列表")
    public Result<IPage<OrdersVO>> getMyOrders(@Valid OrdersQueryReq ordersQueryReq) {
        IPage<OrdersVO> orders = farmerProfileService.getMyOrders(ordersQueryReq);
        return Result.success(orders);
    }

    @GetMapping("/products")
    @Operation(summary = "获取我的商品列表", description = "分页查询农户发布的商品列表")
    public Result<IPage<ProductVO>> getMyProducts(@Valid ProductQueryReq productQueryReq) {
        IPage<ProductVO> products = farmerProfileService.getMyProducts(productQueryReq);
        return Result.success(products);
    }

    @GetMapping("/apply-progress")
    @Operation(summary = "获取入驻申请进度", description = "获取当前用户的入驻申请进度和审核状态")
    public Result<FarmerApplyProgressVO> getApplyProgress() {
        FarmerApplyProgressVO progress = farmerProfileService.getApplyProgress();
        return Result.success(progress);
    }
}
