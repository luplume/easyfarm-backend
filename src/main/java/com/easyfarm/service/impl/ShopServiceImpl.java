package com.easyfarm.service.impl;

import com.easyfarm.entity.Shop;
import com.easyfarm.mapper.ShopMapper;
import com.easyfarm.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 店铺服务实现类
 */
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

}
