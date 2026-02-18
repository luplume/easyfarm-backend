package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Product;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.ProductVO;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.service.IProductCategoryService;
import com.easyfarm.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务实现类
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    @Autowired
    private IProductCategoryService categoryService;

    @Override
    public IPage<ProductVO> getProductPage(ProductQueryReq queryReq) {
        Page<ProductVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        
        if (queryReq.getCategoryId() != null) {
            List<Integer> categoryIds = categoryService.getCategoryIdsWithChildren(queryReq.getCategoryId());
            queryReq.setCategoryIds(categoryIds);
        }
        
        IPage<ProductVO> result = baseMapper.selectProductPage(page, queryReq);
        
        for (ProductVO vo : result.getRecords()) {
            vo.setCategoryPath(categoryService.buildCategoryPath(vo.getCategoryId()));
        }
        
        return result;
    }
}
