package com.easyfarm.service;

import com.easyfarm.entity.Farmer;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.FarmerQueryReq;

/**
 * 农户服务接口
 */
public interface IFarmerService extends IService<Farmer> {

    /**
     * 分页查询农户列表
     * @param farmerQueryReq 查询参数
     * @return 农户列表
     */
    IPage<Farmer> getFarmersByPage(FarmerQueryReq farmerQueryReq);

    /**
     * 提交农户认证
     * @param farmer 农户认证信息
     * @return 提交结果
     * @throws BusinessException 业务异常
     */
    boolean submitAuth(Farmer farmer) throws BusinessException;

    /**
     * 审核农户认证
     * @param id 农户ID
     * @param authStatus 认证状态：2-已认证，3-认证失败
     * @return 审核结果
     * @throws BusinessException 业务异常
     */
    boolean auditAuth(Integer id, Integer authStatus) throws BusinessException;
}
