package com.easyfarm.service;

import com.easyfarm.entity.Admin;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.AdminVo;

public interface IAdminService extends IService<Admin> {

    /**
     * 获取管理员列表
     * @param adminQueryReq 查询参数
     * @return 管理员列表
     */
    IPage<AdminVo> getAdminsByPage(AdminQueryReq adminQueryReq);

    /**
     * 获取管理员详情
     * @param id 管理员ID
     * @return 管理员详情
     */
    AdminVo getAdminById(Integer id);

    /**
     * 创建管理员
     * @param adminCreateReq 创建参数
     */
    void createAdmin(AdminCreateReq adminCreateReq) throws BusinessException;

    /**
     * 更新管理员
     * @param adminUpdateReq 更新参数
     */
    void updateAdmin(AdminUpdateReq adminUpdateReq) throws BusinessException;

    /**
     * 删除管理员
     * @param id 管理员ID
     */
    void deleteAdmin(Integer id) throws BusinessException;
}
