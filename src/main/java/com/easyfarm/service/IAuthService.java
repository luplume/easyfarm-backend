package com.easyfarm.service;

import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.User;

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

    /**
     * 获取当前用户信息
     * @param token 认证token
     * @return 用户信息（包含角色）
     * @throws BusinessException 业务异常
     */
    Object getCurrentUserInfo(String token) throws BusinessException;

    /**
     * 修改当前用户信息
     * @param token 认证token
     * @param user 用户信息
     * @return 修改结果
     * @throws BusinessException 业务异常
     */
    boolean updateCurrentUser(String token, User user) throws BusinessException;

    /**
     * 修改当前用户密码
     * @param token 认证token
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     * @throws BusinessException 业务异常
     */
    boolean updatePassword(String token, String oldPassword, String newPassword) throws BusinessException;
}
