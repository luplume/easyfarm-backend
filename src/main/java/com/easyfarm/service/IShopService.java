package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.ShopCreateReq;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.dto.ShopUpdateReq;
import com.easyfarm.entity.vo.ShopVO;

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

    ShopVO getShopByFarmerId(Integer farmerId);

    ShopVO getMyShop();

    void createShop(ShopCreateReq shopCreateReq);

    void updateShop(ShopUpdateReq shopUpdateReq);

    void deleteShop(Integer id);
}
