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
     * 农户认证
     * @param farmer 农户认证信息
     * @return 提交结果
     * @throws BusinessException 业务异常
     */
    boolean auth(Farmer farmer) throws BusinessException;

    /**
     * 审核农户认证
     * @param id 农户ID
     * @param status 状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用
     * @param remark 备注
     * @return 审核结果
     * @throws BusinessException 业务异常
     */
    boolean audit(Integer id, Integer status, String remark) throws BusinessException;

    /**
     * 更新农户信息
     * @param farmer 农户信息
     * @return 更新结果
     */
    boolean updateFarmer(Farmer farmer);
}
