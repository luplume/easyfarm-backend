package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.vo.ShopVO;

/**
 * 店铺服务接口
 */
public interface IShopService extends IService<Shop> {

    /**
     * 分页查询店铺列表
     * @param queryReq 查询请求参数
     * @return 店铺列表
     */
    IPage<ShopVO> getShopPage(ShopQueryReq queryReq);

    /**
     * 根据ID查询店铺信息
     * @param id 店铺ID
     * @return 店铺信息
     */
    ShopVO getShopById(Integer id);

    /**
     * 根据农户ID查询店铺信息
     * @param farmerId 农户ID
     * @return 店铺信息
     */
    ShopVO getShopByFarmerId(Integer farmerId);

    /**
     * 根据用户ID获取当前用户的店铺信息
     * @param userId 用户ID
     * @return 店铺信息
     */
    ShopVO getMyShop(Integer userId);
}
