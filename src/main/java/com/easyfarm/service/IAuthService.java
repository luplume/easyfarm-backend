package com.easyfarm.service;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.common.BusinessException;

public interface IAuthService {

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应
     * @throws BusinessException 业务异常
     */
    LoginResponse login(LoginRequest loginRequest) throws BusinessException;

    /**
     * 用户注册
     *
     * @param registerRequest 注册请求
     * @throws BusinessException 业务异常
     */
    void register(RegisterRequest registerRequest) throws BusinessException;

    /**
     * 刷新令牌
     * @param token 访问令牌
     * @return 访问令牌和刷新令牌
     * @throws BusinessException 业务异常
     */
    LoginResponse refreshToken(String token) throws BusinessException;

    /**
     * 登出
     *
     * @throws BusinessException 业务异常
     */
    void logout() throws BusinessException;
}
