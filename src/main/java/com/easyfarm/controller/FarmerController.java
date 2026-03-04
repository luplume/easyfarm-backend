package com.easyfarm.controller;

import com.easyfarm.entity.Farmer;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.FarmerQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/farmer")
@Tag(name = "农户管理", description = "农户相关的API")
public class FarmerController {

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 分页查询农户列表
     * @param farmerQueryReq 查询参数
     * @return 农户列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询农户列表", description = "分页查询农户列表接口")
    public Result<?> page(@Valid FarmerQueryReq farmerQueryReq) {
        try {
            IPage<Farmer> result = farmerService.getFarmersByPage(farmerQueryReq);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 根据ID查询农户信息
     * @param id 农户ID
     * @return 农户信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询农户信息", description = "根据ID查询农户详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            Farmer farmer = farmerService.getById(id);
            if (farmer != null) {
                return Result.success(farmer);
            }
            return Result.fail(201, "农户不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 新增农户
     * @param farmer 农户信息
     * @return 新增结果
     */
    @PostMapping("/add")
    @Operation(summary = "新增农户", description = "新增农户信息接口")
    public Result<?> add(@RequestBody Farmer farmer) {
        try {
            boolean success = farmerService.save(farmer);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 更新农户信息
     * @param farmer 农户信息
     * @return 更新结果
     */
    @PutMapping("/update")
    @Operation(summary = "更新农户信息", description = "更新农户信息接口")
    public Result<?> update(@RequestBody Farmer farmer) {
        try {
            boolean success = farmerService.updateById(farmer);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 删除农户
     * @param id 农户ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除农户", description = "删除农户信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = farmerService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 农户认证
     * @param authorization 认证token
     * @param farmer 农户认证信息
     * @return 提交结果
     */
    @PostMapping("/auth")
    @Operation(summary = "农户认证", description = "农户认证申请接口")
    public Result<?> auth(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Farmer farmer) {
        try {
            String token = authorization;
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Claims claims = jwtUtils.parseToken(token);
            Integer userId = (Integer) claims.get("userId");
            
            if (userId == null) {
                return Result.fail(201, "用户信息获取失败，请重新登录");
            }
            
            farmer.setUserId(userId);
            
            boolean success = farmerService.auth(farmer);
            if (success) {
                return Result.success("认证申请提交成功，等待审核");
            }
            return Result.fail(201, "认证申请提交失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 审核农户认证
     * @param id 农户ID
     * @param status 状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用
     * @param remark 备注
     * @return 审核结果
     */
    @PutMapping("/audit/{id}")
    @Operation(summary = "审核农户认证", description = "审核农户认证申请接口")
    public Result<?> audit(@PathVariable Integer id, @RequestParam Integer status, @RequestParam(required = false) String remark) {
        try {
            boolean success = farmerService.audit(id, status, remark);
            if (success) {
                return Result.success("认证审核成功");
            }
            return Result.fail(201, "认证审核失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
