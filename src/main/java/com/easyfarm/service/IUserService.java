package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.UpdateCurrentUserReq;
import com.easyfarm.entity.dto.UpdatePasswordReq;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;

public interface IUserService extends IService<User> {

    /**
     * 分页查询用户列表
     * @param userQueryReq 查询参数
     * @return 用户列表
     */
    IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq);

    /**
     * 根据id查询用户
     * @param id 用户id
     * @return 用户信息
     */
    UserVo getUserById(Integer id);

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     * @throws BusinessException 业务异常
     */
    CurrentUserVo getCurrentUserInfo() throws BusinessException;
    
    /**
     * 新增用户
     * @param userDto 用户信息
     */
    void addUser(UserDto userDto);

    /**
     * 修改用户
     * @param userDto 用户信息
     */
    void updateUser(UserDto userDto);

    /**
     * 更新当前用户信息
     * @param req 修改信息
     * @throws BusinessException 业务异常
     */
    void updateCurrentUser(UpdateCurrentUserReq req) throws BusinessException;

    /**
     * 修改当前用户密码
     * @param req 修改信息
     * @throws BusinessException 业务异常
     */
    void updatePassword(UpdatePasswordReq req) throws BusinessException;

    /**
     * 删除用户
     * @param id 用户id
     */
    void deleteUser(Integer id);
}
