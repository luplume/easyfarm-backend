package com.easyfarm.service;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.common.BusinessException;

/**
 * 认证服务接口
 */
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
     * @param registerRequest 注册请求
     * @return 注册结果
     * @throws BusinessException 业务异常
     */
    boolean register(RegisterRequest registerRequest) throws BusinessException;

    /**
     * 刷新token
     * @param token 旧token
     * @return 新token和刷新token
     * @throws BusinessException 业务异常
     */
    LoginResponse refreshToken(String token) throws BusinessException;

    /**
     * 登出
     * @param token token
     * @return 登出结果
     * @throws BusinessException 业务异常
     */
    boolean logout(String token) throws BusinessException;
}
