package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Role;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.entity.dto.RoleCreateReq;
import com.easyfarm.entity.dto.RoleUpdateReq;
import com.easyfarm.mapper.RoleMapper;
import com.easyfarm.service.IRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    @Override
    public List<Role> getRoles() {
        return baseMapper.selectList(null);
    }

    @Override
    public IPage<Role> getRolesByPage(RoleQueryReq roleQueryReq) {
        Page<Role> page = new Page<>(roleQueryReq.getCurrent(), roleQueryReq.getSize());
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(roleQueryReq.getRoleName()), Role::getRoleName, roleQueryReq.getRoleName())
                .like(StringUtils.isNotBlank(roleQueryReq.getRoleCode()), Role::getRoleCode, roleQueryReq.getRoleCode())
                .like(StringUtils.isNotBlank(roleQueryReq.getDescription()), Role::getDescription, roleQueryReq.getDescription())
                .eq(roleQueryReq.getStatus() != null, Role::getStatus, roleQueryReq.getStatus());

        if (roleQueryReq.getStartTime() != null) {
            queryWrapper.ge(Role::getCreatedTime, roleQueryReq.getStartTime().atStartOfDay());
        }
        if (roleQueryReq.getEndTime() != null) {
            queryWrapper.le(Role::getCreatedTime, roleQueryReq.getEndTime().atTime(23, 59, 59));
        }

        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Role getRoleById(Integer id) {
        return baseMapper.selectById(id);
    }

    @Override
    public void createRole(RoleCreateReq roleCreateReq) throws BusinessException {
        Role existingRole = baseMapper.selectOne(
                new LambdaQueryWrapper<Role>()
                        .eq(Role::getRoleCode, roleCreateReq.getRoleCode())
        );
        if (existingRole != null) {
            throw new BusinessException(201, "角色编码已存在");
        }

        Role existingRoleName = baseMapper.selectOne(
                new LambdaQueryWrapper<Role>()
                        .eq(Role::getRoleName, roleCreateReq.getRoleName())
        );
        if (existingRoleName != null) {
            throw new BusinessException(201, "角色名称已存在");
        }

        Role role = new Role();
        BeanUtils.copyProperties(roleCreateReq, role);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        role.setCreatedTime(LocalDateTime.now());
        role.setUpdatedTime(LocalDateTime.now());
        save(role);
    }

    @Override
    public void updateRole(RoleUpdateReq roleUpdateReq) throws BusinessException {
        Role existingRole = getById(roleUpdateReq.getId());
        if (existingRole == null) {
            throw new BusinessException(201, "角色不存在");
        }

        if (StringUtils.isNotBlank(roleUpdateReq.getRoleCode()) 
                && !roleUpdateReq.getRoleCode().equals(existingRole.getRoleCode())) {
            Role codeRole = baseMapper.selectOne(
                    new LambdaQueryWrapper<Role>()
                            .eq(Role::getRoleCode, roleUpdateReq.getRoleCode())
            );
            if (codeRole != null) {
                throw new BusinessException(201, "角色编码已存在");
            }
        }

        if (StringUtils.isNotBlank(roleUpdateReq.getRoleName()) 
                && !roleUpdateReq.getRoleName().equals(existingRole.getRoleName())) {
            Role nameRole = baseMapper.selectOne(
                    new LambdaQueryWrapper<Role>()
                            .eq(Role::getRoleName, roleUpdateReq.getRoleName())
            );
            if (nameRole != null) {
                throw new BusinessException(201, "角色名称已存在");
            }
        }

        BeanUtils.copyProperties(roleUpdateReq, existingRole, "id", "createdTime");
        existingRole.setUpdatedTime(LocalDateTime.now());
        updateById(existingRole);
    }

    @Override
    public void deleteRole(Integer id) throws BusinessException {
        Role role = getById(id);
        if (role == null) {
            throw new BusinessException(201, "角色不存在");
        }

        removeById(id);
    }
}
