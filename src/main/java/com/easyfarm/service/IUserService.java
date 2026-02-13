package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户基础表 服务类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
public interface IUserService extends IService<User> {
    List<UserVo> getUsers(UserQueryReq userQueryReq);

    IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq);

    UserVo getUserById(Integer id);

    boolean addUser(UserDto userDto);

    boolean updateUser(UserDto userDto);

    boolean deleteUser(Integer id);
}
