package com.easyfarm.controller;

import com.easyfarm.entity.UserRole;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.UserRoleQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/user-role")
@Tag(name = "用户角色管理", description = "用户角色相关的API")
public class UserRoleController {

    @Autowired
    private IUserRoleService userRoleService;

    @GetMapping("/page")
    @Operation(summary = "分页查询用户角色列表", description = "分页查询用户角色列表接口")
    public Result<?> page(@Valid UserRoleQueryReq userRoleQueryReq) {
        try {
            Page<UserRole> page = new Page<>(userRoleQueryReq.getCurrent(), userRoleQueryReq.getSize());
            LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(userRoleQueryReq.getUserId() != null, UserRole::getUserId, userRoleQueryReq.getUserId())
                    .eq(userRoleQueryReq.getRoleId() != null, UserRole::getRoleId, userRoleQueryReq.getRoleId())
                    .orderByDesc(UserRole::getCreatedTime);
            IPage<UserRole> result = userRoleService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户角色信息", description = "根据ID查询用户角色详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            UserRole userRole = userRoleService.getById(id);
            if (userRole != null) {
                return Result.success(userRole);
            }
            return Result.fail(201, "用户角色不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增用户角色", description = "新增用户角色信息接口")
    public Result<?> add(@RequestBody UserRole userRole) {
        try {
            boolean success = userRoleService.save(userRole);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户角色信息", description = "更新用户角色信息接口")
    public Result<?> update(@RequestBody UserRole userRole) {
        try {
            boolean success = userRoleService.updateById(userRole);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户角色", description = "删除用户角色信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = userRoleService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
