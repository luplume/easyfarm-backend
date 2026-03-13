package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.UserRole;
import com.easyfarm.entity.dto.UserRoleCreateReq;
import com.easyfarm.entity.dto.UserRoleQueryReq;
import com.easyfarm.entity.dto.UserRoleUpdateReq;
import com.easyfarm.mapper.UserRoleMapper;
import com.easyfarm.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

    @Override
    public IPage<UserRole> getUserRolesByPage(UserRoleQueryReq userRoleQueryReq) {
        Page<UserRole> page = new Page<>(userRoleQueryReq.getCurrent(), userRoleQueryReq.getSize());
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userRoleQueryReq.getUserId() != null, UserRole::getUserId, userRoleQueryReq.getUserId())
                .eq(userRoleQueryReq.getRoleId() != null, UserRole::getRoleId, userRoleQueryReq.getRoleId())
                .orderByDesc(UserRole::getCreatedTime);
        return this.page(page, queryWrapper);
    }

    @Override
    public void createUserRole(UserRoleCreateReq userRoleCreateReq) {
        UserRole userRole = new UserRole();
        BeanUtils.copyProperties(userRoleCreateReq, userRole);
        this.save(userRole);
    }

    @Override
    public void updateUserRole(UserRoleUpdateReq userRoleUpdateReq) {
        UserRole userRole = new UserRole();
        BeanUtils.copyProperties(userRoleUpdateReq, userRole);
        this.updateById(userRole);
    }

    @Override
    public void deleteUserRole(Integer id) {
        this.removeById(id);
    }
}
