package com.easyfarm.service.impl;

import com.easyfarm.entity.ProductData;
import com.easyfarm.mapper.ProductDataMapper;
import com.easyfarm.service.IProductDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 商品数据表 服务实现类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Service
public class ProductDataServiceImpl extends ServiceImpl<ProductDataMapper, ProductData> implements IProductDataService {

}
