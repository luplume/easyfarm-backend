package com.easyfarm.service.impl;

import com.easyfarm.entity.Product;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 商品服务实现类
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

}
