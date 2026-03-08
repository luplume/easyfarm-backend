package com.easyfarm.entity.dto;

import com.easyfarm.entity.vo.LoginUserVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录响应DTO")
public class LoginResponse {

    @Schema(description = "访问token")
    private String accessToken;

    @Schema(description = "刷新token")
    private String refreshToken;

    @Schema(description = "token类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "用户信息")
    private LoginUserVo user;
}
