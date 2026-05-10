package com.easyfarm.service;

import com.easyfarm.entity.ShoppingCart;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.CartVo;
import java.util.List;

public interface ICartService extends IService<ShoppingCart> {

    /**
     * 获取购物车列表
     * @param cartQueryReq 查询参数
     * @return 购物车列表
     */
    IPage<CartVo> getCartsByPage(CartQueryReq cartQueryReq);

    /**
     * 获取购物车详情
     * @param id 购物车ID
     * @return 购物车详情
     */
    CartVo getCartById(Integer id);

    /**
     * 创建购物车
     * @param cartCreateReq 创建参数
     */
    void createCart(CartCreateReq cartCreateReq) throws BusinessException;

    /**
     * 更新购物车
     * @param cartUpdateReq 更新参数
     */
    void updateCart(CartUpdateReq cartUpdateReq) throws BusinessException;

    /**
     * 删除购物车
     * @param id 购物车ID
     */
    void deleteCart(Integer id) throws BusinessException;

    /**
     * 批量删除购物车
     * @param ids 购物车ID列表
     */
    void deleteBatch(List<Integer> ids) throws BusinessException;
}
