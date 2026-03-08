package com.easyfarm.controller;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.service.IAuthService;
import com.easyfarm.common.Result;
import com.easyfarm.entity.User;
import com.easyfarm.entity.dto.UserUpdatePasswordReq;
import com.easyfarm.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "登录认证相关的API")
public class AuthController {

    @Autowired
    private IAuthService authService;
    
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = authService.login(loginRequest);
        return Result.success(loginResponse);
    }

    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    public Result<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        boolean success = authService.register(registerRequest);
        if (success) {
            return Result.success("注册成功");
        }
        return Result.fail(201, "注册失败");
    }

    /**
     * 刷新token
     * @param refreshToken 刷新token
     * @return 新token和刷新token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新token", description = "刷新token接口")
    public Result<LoginResponse> refreshToken(@RequestHeader("Authorization") String refreshToken) {
        refreshToken = jwtUtils.extractTokenFromBearer(refreshToken);
        LoginResponse loginResponse = authService.refreshToken(refreshToken);
        return Result.success(loginResponse);
    }

    /**
     * 登出
     * @return 登出结果
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出接口")
    public Result<?> logout() {
        boolean success = authService.logout();
        if (success) {
            return Result.success("登出成功");
        }
        return Result.fail(201, "登出失败");
    }

    /**
     * 查询当前用户信息
     * @return 当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "查询当前用户信息", description = "查询当前登录用户的详细信息")
    public Result<CurrentUserVo> getCurrentUserInfo() {
        CurrentUserVo userInfo = authService.getCurrentUserInfo();
        return Result.success(userInfo);
    }

    /**
     * 修改当前用户信息
     * @param user 用户信息
     * @return 修改结果
     */
    @PutMapping("/updateCurrentUser")
    @Operation(summary = "修改当前用户信息", description = "修改当前登录用户的详细信息")
    public Result<?> updateCurrentUser(@Valid @RequestBody User user) {
        boolean updated = authService.updateCurrentUser(user);
        if (updated) {
            return Result.success("用户信息修改成功");
        }
        return Result.fail(201, "用户信息修改失败");
    }

    /**
     * 修改当前用户密码
     * @param userUpdatePasswordReq 密码修改请求
     * @return 修改结果
     */
    @PostMapping("/updatePassword")
    @Operation(summary = "修改当前用户密码", description = "修改当前登录用户的密码")
    public Result<?> updatePassword(@Valid @RequestBody UserUpdatePasswordReq userUpdatePasswordReq) {
        String oldPassword = userUpdatePasswordReq.getOldPassword();
        String newPassword = userUpdatePasswordReq.getNewPassword();
        
        boolean updated = authService.updatePassword(oldPassword, newPassword);
        if (updated) {
            return Result.success("密码修改成功");
        }
        return Result.fail(201, "密码修改失败");
    }
}
