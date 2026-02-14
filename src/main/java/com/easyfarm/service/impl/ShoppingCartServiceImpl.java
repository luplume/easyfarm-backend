package com.easyfarm.service.impl;

import com.easyfarm.entity.ShoppingCart;
import com.easyfarm.mapper.ShoppingCartMapper;
import com.easyfarm.service.IShoppingCartService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 购物车服务实现类
 */
@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements IShoppingCartService {

}
