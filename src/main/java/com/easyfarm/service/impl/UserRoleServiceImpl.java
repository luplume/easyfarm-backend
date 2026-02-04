package com.easyfarm.service.impl;

import com.easyfarm.entity.UserRole;
import com.easyfarm.mapper.UserRoleMapper;
import com.easyfarm.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户角色关联表 服务实现类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

}
