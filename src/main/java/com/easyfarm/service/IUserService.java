package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 查询用户列表
     * @param userQueryReq 查询参数
     * @return 用户列表
     */
    List<UserVo> getUsers(UserQueryReq userQueryReq);

    /**
     * 分页查询用户列表
     * @param userQueryReq 查询参数
     * @return 分页用户列表
     */
    IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq);

    /**
     * 根据id查询用户信息
     * @param id 用户id
     * @return 用户信息
     */
    UserVo getUserById(Integer id);

    /**
     * 根据id查询当前用户信息
     * @param id 用户id
     * @return 当前用户信息
     */
    CurrentUserVo getCurrentUserById(Integer id);

    /**
     * 新增用户
     * @param userDto 用户信息
     * @return 新增结果
     */
    boolean addUser(UserDto userDto);

    /**
     * 修改用户
     * @param userDto 用户信息
     * @return 修改结果
     */
    boolean updateUser(UserDto userDto);

    /**
     * 删除用户
     * @param id 用户id
     * @return 删除结果
     */
    boolean deleteUser(Integer id);
}
