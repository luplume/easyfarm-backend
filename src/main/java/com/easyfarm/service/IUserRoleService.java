package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.UserRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.UserRoleQueryReq;

public interface IUserRoleService extends IService<UserRole> {

    /**
     * 分页查询用户角色列表
     * @param userRoleQueryReq 查询参数
     * @return 用户角色列表
     */
    IPage<UserRole> getUserRolesByPage(UserRoleQueryReq userRoleQueryReq);
}
