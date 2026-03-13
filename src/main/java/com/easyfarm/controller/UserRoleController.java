package com.easyfarm.controller;

import com.easyfarm.entity.UserRole;
import com.easyfarm.entity.dto.UserRoleCreateReq;
import com.easyfarm.entity.dto.UserRoleUpdateReq;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.UserRoleQueryReq;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/user-roles")
@Tag(name = "用户角色管理", description = "用户角色相关的API")
public class UserRoleController {

    @Autowired
    private IUserRoleService userRoleService;

    @GetMapping
    @Operation(summary = "分页查询用户角色列表", description = "分页查询用户角色列表接口")
    public Result<IPage<UserRole>> page(@Valid UserRoleQueryReq userRoleQueryReq) {
        return Result.success(userRoleService.getUserRolesByPage(userRoleQueryReq));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户角色信息", description = "根据ID查询用户角色详细信息接口")
    public Result<UserRole> getById(
            @Parameter(description = "用户角色ID") @PathVariable Integer id) {
        return Result.success(userRoleService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增用户角色", description = "新增用户角色信息接口")
    public Result<Void> create(@Valid @RequestBody UserRoleCreateReq userRoleCreateReq) {
        userRoleService.createUserRole(userRoleCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户角色信息", description = "更新用户角色信息接口")
    public Result<Void> update(
            @Parameter(description = "用户角色ID") @PathVariable Integer id,
            @Valid @RequestBody UserRoleUpdateReq userRoleUpdateReq) {
        userRoleUpdateReq.setId(id);
        userRoleService.updateUserRole(userRoleUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户角色", description = "删除用户角色信息接口")
    public Result<Void> delete(
            @Parameter(description = "用户角色ID") @PathVariable Integer id) {
        userRoleService.deleteUserRole(id);
        return Result.success();
    }
}
