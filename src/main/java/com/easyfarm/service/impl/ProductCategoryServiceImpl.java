package com.easyfarm.service.impl;

import com.easyfarm.entity.ProductCategory;
import com.easyfarm.mapper.ProductCategoryMapper;
import com.easyfarm.service.IProductCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 商品分类服务实现类
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements IProductCategoryService {

}
