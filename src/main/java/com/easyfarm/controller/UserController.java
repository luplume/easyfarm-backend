package com.easyfarm.controller;

import com.easyfarm.common.vo.Result;
import com.easyfarm.common.vo.PasswordUpdateRequest;
import com.easyfarm.entity.User;
import com.easyfarm.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户基础表 前端控制器
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户相关的API")
public class UserController {

    @Autowired
    IUserService userService;

    @GetMapping("/list")
    @Operation(summary = "获取所有用户列表")
    public Result<List<User>> list() {
        List<User> list = userService.list();
        return Result.success("查询成功", list);
    }

    @PostMapping("/login")
    @Operation(summary = "登录")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        Map<String, Object> data = userService.login(user);
        if (data != null) {
            return Result.success(data);
        }
        return Result.fail(202, "用户名或密码错误");
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<Map<String, Object>> info(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Map<String, Object> data = userService.info(authorization);
        if (data != null) {
            return Result.success(data);
        }
        return Result.fail(203, "用户信息无效，请重新登录");
    }

    @PostMapping("/logout")
    @Operation(summary = "注销登录")
    public Result<?> logout(@RequestHeader(value = "Authorization", required = false) String authorization, @RequestHeader(value = "X-Token", required = false) String token) {
        // 优先从Authorization header获取token
        if (authorization != null && authorization.startsWith("user:")) {
            token = authorization.substring(5);
        }
        userService.logout(token);
        return Result.success();
    }

    @PutMapping("/update")
    @Operation(summary = "修改用户信息")
    public Result<?> updateUser(@RequestHeader(value = "Authorization", required = false) String authorization, @RequestBody User user) {
        boolean result = userService.updateUser(authorization, user);
        if (result) {
            return Result.success("用户信息修改成功");
        }
        return Result.fail(205, "用户信息修改失败");
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "修改密码")
    public Result<?> updatePassword(@RequestHeader(value = "Authorization", required = false) String authorization, @RequestBody PasswordUpdateRequest passwordUpdateRequest) {
        String oldPassword = passwordUpdateRequest.getOldPassword();
        String newPassword = passwordUpdateRequest.getNewPassword();
        boolean result = userService.updatePassword(authorization, oldPassword, newPassword);
        if (result) {
            return Result.success("密码修改成功");
        }
        return Result.fail(204, "旧密码错误或修改失败");
    }
}
