package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.UserRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.UserRoleCreateReq;
import com.easyfarm.entity.dto.UserRoleQueryReq;
import com.easyfarm.entity.dto.UserRoleUpdateReq;

public interface IUserRoleService extends IService<UserRole> {

    /**
     * 分页查询用户角色列表
     * @param userRoleQueryReq 查询参数
     * @return 用户角色列表
     */
    IPage<UserRole> getUserRolesByPage(UserRoleQueryReq userRoleQueryReq);

    /**
     * 创建用户角色
     * @param userRoleCreateReq 创建参数
     */
    void createUserRole(UserRoleCreateReq userRoleCreateReq);

    /**
     * 更新用户角色信息
     * @param userRoleUpdateReq 更新参数
     */
    void updateUserRole(UserRoleUpdateReq userRoleUpdateReq);

    /**
     * 删除用户角色
     * @param id 用户角色id
     */
    void deleteUserRole(Integer id);
}
