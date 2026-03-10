package com.easyfarm.service;

import com.easyfarm.entity.Farmer;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.FarmerVo;

public interface IFarmerService extends IService<Farmer> {

    /**
     * 分页查询农户列表
     * @param farmerQueryReq 查询参数
     * @return 农户列表
     */
    IPage<FarmerVo> getFarmersByPage(FarmerQueryReq farmerQueryReq);

    /**
     * 根据id查询农户信息
     * @param id 农户id
     * @return 农户信息
     */
    FarmerVo getFarmerById(Integer id);

    /**
     * 创建农户
     * @param farmerCreateReq 创建参数
     */
    void createFarmer(FarmerCreateReq farmerCreateReq) throws BusinessException;

    /**
     * 更新农户信息
     * @param farmerUpdateReq 更新参数
     */
    void updateFarmer(FarmerUpdateReq farmerUpdateReq) throws BusinessException;

    /**
     * 删除农户
     * @param id 农户id
     */
    void deleteFarmer(Integer id) throws BusinessException;

    /**
     * 认证农户
     * @param farmerAuthReq 认证参数
     */
    void auth(FarmerAuthReq farmerAuthReq) throws BusinessException;

    /**
     * 审核农户
     * @param farmerAuditReq 审核参数
     */
    void audit(FarmerAuditReq farmerAuditReq) throws BusinessException;

    /**
     * 获取当前用户农户信息
     * @return 农户信息
     */
    FarmerVo getCurrentFarmer();

    /**
     * 禁用/解禁农户
     * @param farmerToggleStatusReq 禁用/解禁参数
     */
    void toggleStatus(FarmerToggleStatusReq farmerToggleStatusReq) throws BusinessException;
}
