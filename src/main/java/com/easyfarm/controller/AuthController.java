package com.easyfarm.controller;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.service.IAuthService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.User;
import com.easyfarm.entity.dto.UserUpdatePasswordReq;
import com.easyfarm.service.IUserService;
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
@Tag(name = "认证管理", description = "登录、注册、刷新token等接口")
public class AuthController {

    @Autowired
    private IAuthService authService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private IUserService userService;

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse loginResponse = authService.login(loginRequest);
            return Result.success(loginResponse);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    public Result<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            boolean success = authService.register(registerRequest);
            if (success) {
                return Result.success("注册成功");
            }
            return Result.fail(201, "注册失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 刷新token
     * @param refreshToken 刷新token
     * @return 新token和刷新token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新token", description = "刷新token接口")
    public Result<LoginResponse> refreshToken(@RequestHeader("Authorization") String refreshToken) {
        try {
            // 去除前缀
            if (refreshToken.startsWith("Bearer ")) {
                refreshToken = refreshToken.substring(7);
            }
            LoginResponse loginResponse = authService.refreshToken(refreshToken);
            return Result.success(loginResponse);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 登出
     * @param token token
     * @return 登出结果
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出接口")
    public Result<?> logout(@RequestHeader("Authorization") String token) {
        // 去除前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        try {
            boolean success = authService.logout(token);
            if (success) {
                return Result.success("登出成功");
            }
            return Result.fail(201, "登出失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 查询当前用户信息
     * @param authorization 认证token
     * @return 当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "查询当前用户信息", description = "查询当前登录用户的详细信息")
    public Result<?> getCurrentUserInfo(@RequestHeader("Authorization") String authorization) {
        // 去除前缀
        if (authorization.startsWith("Bearer ")) {
            authorization = authorization.substring(7);
        }
        try {
            // 验证token
            if (jwtUtils.validateToken(authorization)) {
                // 从token中获取用户ID
                Integer userId = (Integer) jwtUtils.getClaimFromToken(authorization, "userId");
                if (userId != null) {
                    // 查询用户信息
                    User user = userService.getById(userId);
                    if (user != null) {
                        return Result.success(user);
                    }
                }
            }
            return Result.fail(201, "用户信息获取失败");
        } catch (Exception e) {
            return Result.fail(201, "token无效或已过期");
        }
    }

    /**
     * 修改当前用户信息
     * @param authorization 认证token
     * @param user 用户信息
     * @return 修改结果
     */
    @PutMapping("/updateCurrentUser")
    @Operation(summary = "修改当前用户信息", description = "修改当前登录用户的详细信息")
    public Result<?> updateCurrentUser(@RequestHeader("Authorization") String authorization, @RequestBody User user) {
        // 去除前缀
        if (authorization.startsWith("Bearer ")) {
            authorization = authorization.substring(7);
        }
        try {
            boolean updated = authService.updateCurrentUser(authorization, user);
            if (updated) {
                return Result.success("用户信息修改成功");
            }
            return Result.fail(201, "用户信息修改失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 修改当前用户密码
     * @param authorization 认证token
     * @param userUpdatePasswordReq 密码修改请求
     * @return 修改结果
     */
    @PostMapping("/updatePassword")
    @Operation(summary = "修改当前用户密码", description = "修改当前登录用户的密码")
    public Result<?> updatePassword(@RequestHeader("Authorization") String authorization, @Valid @RequestBody UserUpdatePasswordReq userUpdatePasswordReq) {
        // 去除前缀
        if (authorization.startsWith("Bearer ")) {
            authorization = authorization.substring(7);
        }
        try {
            String oldPassword = userUpdatePasswordReq.getOldPassword();
            String newPassword = userUpdatePasswordReq.getNewPassword();
            
            boolean updated = authService.updatePassword(authorization, oldPassword, newPassword);
            if (updated) {
                return Result.success("密码修改成功");
            }
            return Result.fail(201, "密码修改失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
