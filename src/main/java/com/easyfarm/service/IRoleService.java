package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.entity.dto.RoleCreateReq;
import com.easyfarm.entity.dto.RoleUpdateReq;
import com.easyfarm.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;

import java.util.List;

public interface IRoleService extends IService<Role> {

    /**
     * 获取所有角色
     * @return 角色列表
     */
    List<Role> getRoles();

    /**
     * 获取角色分页列表
     * @param roleQueryReq 查询参数
     * @return 角色分页列表
     */
    IPage<Role> getRolesByPage(RoleQueryReq roleQueryReq);

    /**
     * 根据ID获取角色
     * @param id 角色ID
     * @return 角色
     */
    Role getRoleById(Integer id);

    /**
     * 创建角色
     * @param roleCreateReq 创建参数
     * @throws BusinessException 业务异常
     */
    void createRole(RoleCreateReq roleCreateReq) throws BusinessException;

    /**
     * 更新角色
     * @param roleUpdateReq 更新参数
     * @throws BusinessException 业务异常
     */
    void updateRole(RoleUpdateReq roleUpdateReq) throws BusinessException;

    /**
     * 删除角色
     * @param id 角色ID
     * @throws BusinessException 业务异常
     */
    void deleteRole(Integer id) throws BusinessException;
}
