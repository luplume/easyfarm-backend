package com.easyfarm.entity.dto;

import com.easyfarm.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
@Schema(description = "登录响应DTO")
public class LoginResponse {

    /**
     * 访问token
     */
    @Schema(description = "访问token")
    private String accessToken;
    /**
     * 刷新token
     */
    @Schema(description = "刷新token")
    private String refreshToken;

    /**
     * token类型
     */
    @Schema(description = "token类型", example = "Bearer")
    private String tokenType;

    /**
     * 用户信息
     */
    @Schema(description = "用户信息")
    private User user;
}
