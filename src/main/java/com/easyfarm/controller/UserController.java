package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.UpdateCurrentUserReq;
import com.easyfarm.entity.dto.UpdatePasswordReq;
import com.easyfarm.entity.dto.UserCreateReq;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.dto.UserUpdateReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户相关的API")
public class UserController {

    @Autowired
    IUserService userService;

    @GetMapping
    @Operation(summary = "分页查询用户列表", description = "分页查询用户列表接口")
    public Result<IPage<UserVo>> page(@Valid UserQueryReq userQueryReq) {
        return Result.success(userService.getUsersByPage(userQueryReq));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户信息", description = "根据ID查询用户信息接口")
    public Result<UserVo> getById(
            @Parameter(description = "用户ID") @PathVariable Integer id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "新增用户", description = "新增用户接口")
    public Result<Void> create(@Valid @RequestBody UserCreateReq userCreateReq) {
        userService.createUser(userCreateReq);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新用户信息", description = "更新用户信息接口")
    public Result<Void> update(
            @Parameter(description = "用户ID") @PathVariable Integer id,
            @Valid @RequestBody UserUpdateReq userUpdateReq) {
        userUpdateReq.setId(id);
        userService.updateUser(userUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除用户接口")
    public Result<Void> delete(
            @Parameter(description = "用户ID") @PathVariable Integer id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public Result<CurrentUserVo> getCurrentUser() {
        return Result.success(userService.getCurrentUserInfo());
    }

    @PutMapping("/me")
    @Operation(summary = "更新当前用户信息", description = "更新当前登录用户的详细信息")
    public Result<Void> updateCurrentUser(@Valid @RequestBody UpdateCurrentUserReq request) {
        userService.updateCurrentUser(request);
        return Result.success();
    }

    @PutMapping("/me/password")
    @Operation(summary = "修改当前用户密码", description = "修改当前登录用户的密码")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordReq request) {
        userService.updatePassword(request);
        return Result.success();
    }
}
