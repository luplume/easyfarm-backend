package com.easyfarm.controller;

import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.FarmerVo;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/farmers")
@Tag(name = "农户管理", description = "农户相关的API")
public class FarmerController {

    @Autowired
    private IFarmerService farmerService;

    @GetMapping
    @Operation(summary = "分页查询农户列表", description = "分页查询农户列表接口")
    public Result<IPage<FarmerVo>> page(@Valid FarmerQueryReq farmerQueryReq) {
        IPage<FarmerVo> result = farmerService.getFarmersByPage(farmerQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询农户信息", description = "根据ID查询农户详细信息接口")
    public Result<FarmerVo> getById(
            @Parameter(description = "农户ID") @PathVariable Integer id) {
        FarmerVo farmer = farmerService.getFarmerById(id);
        return Result.success(farmer);
    }

    @PostMapping
    @Operation(summary = "新增农户", description = "新增农户信息接口")
    public Result<Void> create(@Valid @RequestBody FarmerCreateReq farmerCreateReq) {
        farmerService.createFarmer(farmerCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新农户信息", description = "更新农户信息接口")
    public Result<Void> update(
            @Parameter(description = "农户ID") @PathVariable Integer id,
            @Valid @RequestBody FarmerUpdateReq farmerUpdateReq) {
        farmerUpdateReq.setId(id);
        farmerService.updateFarmer(farmerUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除农户", description = "删除农户信息接口")
    public Result<Void> delete(
            @Parameter(description = "农户ID") @PathVariable Integer id) {
        farmerService.deleteFarmer(id);
        return Result.success();
    }

    @PostMapping("/auth")
    @Operation(summary = "农户认证申请", description = "农户认证申请接口")
    public Result<Void> auth(@Valid @RequestBody FarmerAuthReq farmerAuthReq) {
        farmerService.auth(farmerAuthReq);
        return Result.success();
    }

    @PutMapping("/{id}/audit")
    @Operation(summary = "审核农户认证", description = "审核农户认证申请接口")
    public Result<Void> audit(
            @Parameter(description = "农户ID") @PathVariable Integer id,
            @Valid @RequestBody FarmerAuditReq farmerAuditReq) {
        farmerAuditReq.setId(id);
        farmerService.audit(farmerAuditReq);
        return Result.success();
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前用户农户信息", description = "获取当前登录用户的农户认证信息")
    public Result<FarmerVo> getCurrentFarmer() {
        FarmerVo farmer = farmerService.getCurrentFarmer();
        return Result.success(farmer);
    }

    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "禁用/解禁农户", description = "禁用或解禁农户接口")
    public Result<Void> toggleStatus(
            @Parameter(description = "农户ID") @PathVariable Integer id,
            @Valid @RequestBody FarmerToggleStatusReq farmerToggleStatusReq) {
        farmerToggleStatusReq.setId(id);
        farmerService.toggleStatus(farmerToggleStatusReq);
        return Result.success();
    }
}
