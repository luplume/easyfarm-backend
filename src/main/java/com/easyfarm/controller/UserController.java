package com.easyfarm.controller;

import com.easyfarm.common.vo.Result;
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
    public Result<Map<String, Object>> info(@RequestParam("token") String token) {
        Map<String, Object> data = userService.info(token);
        if (data != null) {
            return Result.success(data);
        }
        return Result.fail(203, "用户信息无效，请重新登录");
    }

    @PostMapping("/logout")
    @Operation(summary = "注销登录")
    public Result<?> logout(@RequestHeader("X-Token") String token) {
        userService.logout(token);
        return Result.success();
    }
}
