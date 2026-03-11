package com.easyfarm.service;

import com.easyfarm.entity.ShopData;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.ShopDataVo;

public interface IShopDataService extends IService<ShopData> {

    /**
     * 分页查询店铺数据列表
     * @param shopDataQueryReq 查询参数
     * @return 店铺数据列表
     */
    IPage<ShopDataVo> getShopDataByPage(ShopDataQueryReq shopDataQueryReq);

    /**
     * 根据id查询店铺数据信息
     * @param id 店铺数据id
     * @return 店铺数据信息
     */
    ShopDataVo getShopDataById(Integer id);

    /**
     * 创建店铺数据
     * @param shopDataCreateReq 创建参数
     */
    void createShopData(ShopDataCreateReq shopDataCreateReq) throws BusinessException;

    /**
     * 更新店铺数据信息
     * @param shopDataUpdateReq 更新参数
     */
    void updateShopData(ShopDataUpdateReq shopDataUpdateReq) throws BusinessException;

    /**
     * 删除店铺数据
     * @param id 店铺数据id
     */
    void deleteShopData(Integer id) throws BusinessException;
}
