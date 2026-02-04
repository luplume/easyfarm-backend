package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.entity.Role;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.entity.vo.RoleVo;
import com.easyfarm.mapper.RoleMapper;
import com.easyfarm.service.IRoleService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    /**
     * 查询所有角色
     */
    @Override
    public List<Role> getRoles() {
        return baseMapper.selectList(null);
    }

    /**
     * 分页查询角色列表
     */
    @Override
    public IPage<Role> getRolesByPage(RoleQueryReq roleQueryReq) {
        Page<Role> page = new Page<>(roleQueryReq.getCurrent(), roleQueryReq.getSize());
        // 构建查询条件
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(roleQueryReq.getRoleName()), Role::getRoleName, roleQueryReq.getRoleName())
                .like(StringUtils.isNotBlank(roleQueryReq.getRoleCode()), Role::getRoleCode, roleQueryReq.getRoleCode())
                .like(StringUtils.isNotBlank(roleQueryReq.getDescription()), Role::getDescription, roleQueryReq.getDescription())
                .eq(roleQueryReq.getStatus() != null, Role::getStatus, roleQueryReq.getStatus());

        if (roleQueryReq.getStartTime() != null) {
            queryWrapper.ge(Role::getCreatedTime, roleQueryReq.getStartTime().atStartOfDay());
        }
        if (roleQueryReq.getEndTime() != null) {
            queryWrapper.le(Role::getCreatedTime, roleQueryReq.getEndTime().atTime(LocalTime.MAX));
        }

        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 根据ID查询角色详情
     */
    @Override
    public Role getRoleById(Integer id) {
        return baseMapper.selectById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public boolean addRole(Role role) {
        return save(role);
    }

    /**
     * 更新角色
     */
    @Override
    public boolean updateRole(Role role) {
        return baseMapper.updateById(role) > 0;
    }

    /**
     * 删除角色
     */
    @Override
    public boolean deleteRole(Integer id) {
        return removeById(id);
    }

    /**
     * 将Role实体转换为RoleVo
     * @param role 角色实体
     * @return 角色VO
     */
    private RoleVo convertToVo(Role role) {
        RoleVo roleVo = new RoleVo();
        roleVo.setId(role.getId());
        roleVo.setName(role.getRoleName());
        roleVo.setCode(role.getRoleCode());
        roleVo.setDescription(role.getDescription());
        return roleVo;
    }
}