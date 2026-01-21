package com.easyfarm.service;

import com.easyfarm.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * <p>
 * 用户基础表 服务类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
public interface IUserService extends IService<User> {

    Map<String, Object> login(User user);

    Map<String, Object> info(String token);

    void logout(String token);

    boolean updatePassword(String token, String oldPassword, String newPassword);

    boolean updateUser(String token, User user);
}
