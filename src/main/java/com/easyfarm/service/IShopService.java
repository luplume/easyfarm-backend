package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.ShopCreateReq;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.dto.ShopUpdateReq;
import com.easyfarm.entity.vo.HotProductVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.entity.vo.ShopStatsVO;
import com.easyfarm.entity.vo.ShopVO;

import java.util.List;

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
     * 获取当前登录用户的店铺信息
     * @return 店铺信息
     */
    ShopVO getMyShop();

    /**
     * 获取当前登录用户的店铺数据概览
     * @return 店铺数据概览
     */
    ShopStatsVO getMyShopStats();

    /**
     * 获取当前登录用户的热销商品
     * @param limit 限制数量
     * @return 热销商品列表
     */
    List<HotProductVO> getMyHotProducts(Integer limit);

    /**
     * 获取当前登录用户的最近订单
     * @param limit 限制数量
     * @return 最近订单列表
     */
    List<OrdersVO> getMyRecentOrders(Integer limit);

    /**
     * 创建店铺
     * @param shopCreateReq 创建店铺请求参数
     */
    void createShop(ShopCreateReq shopCreateReq);

    /**
     * 更新店铺信息
     * @param shopUpdateReq 更新店铺请求参数
     */
    void updateShop(ShopUpdateReq shopUpdateReq);

    /**
     * 切换店铺状态
     * @param status 状态
     */
    void toggleStatus(Integer status);

    /**
     * 删除店铺
     * @param id 店铺ID
     */
    void deleteShop(Integer id);
}
