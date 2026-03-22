package com.easyfarm.controller;

import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.security.TokenService;
import com.easyfarm.service.IAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "登录认证相关的API")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;
    private final TokenService tokenService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新token")
    public Result<LoginResponse> refreshToken(@RequestHeader("Authorization") String token) {
        String refreshToken = tokenService.extractToken(token);
        return Result.success(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }
}
