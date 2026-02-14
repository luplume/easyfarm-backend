package com.easyfarm.service.impl;

import com.easyfarm.entity.UserRole;
import com.easyfarm.mapper.UserRoleMapper;
import com.easyfarm.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 用户角色服务实现类
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

}
