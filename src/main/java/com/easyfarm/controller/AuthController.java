package com.easyfarm.controller;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.entity.dto.UpdateCurrentUserReq;
import com.easyfarm.entity.dto.UpdatePasswordReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.service.IAuthService;
import com.easyfarm.common.Result;
import com.easyfarm.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "登录认证相关的API")
public class AuthController {

    @Autowired
    private IAuthService authService;
    
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新token", description = "刷新token接口")
    public Result<LoginResponse> refreshToken(@RequestHeader("Authorization") String token) {
        String refreshToken = jwtUtils.extractTokenFromBearer(token);
        return Result.success(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出接口")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public Result<CurrentUserVo> getCurrentUser() {
        return Result.success(authService.getCurrentUserInfo());
    }

    @PutMapping("/me")
    @Operation(summary = "更新当前用户信息", description = "更新当前登录用户的详细信息")
    public Result<Void> updateCurrentUser(@Valid @RequestBody UpdateCurrentUserReq request) {
        authService.updateCurrentUser(request);
        return Result.success();
    }

    @PutMapping("/me/password")
    @Operation(summary = "修改当前用户密码", description = "修改当前登录用户的密码")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordReq request) {
        authService.updatePassword(request);
        return Result.success();
    }
}
