package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
public interface IRoleService extends IService<Role> {

    /**
     * 查询所有角色
     * @return 角色列表
     */
    List<Role> getRoles();

    /**
     * 分页查询角色列表
     * @param roleQueryReq 角色查询请求
     * @return 分页角色列表
     */
    IPage<Role> getRolesByPage(RoleQueryReq roleQueryReq);

    /**
     * 根据ID查询角色详情
     * @param id 角色ID
     * @return 角色详情
     */
    Role getRoleById(Integer id);

    /**
     * 新增角色
     * @param role 角色信息
     * @return 新增结果
     */
    boolean addRole(Role role);

    /**
     * 更新角色
     * @param role 角色信息
     * @return 更新结果
     */
    boolean updateRole(Role role);

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    boolean deleteRole(Integer id);
}