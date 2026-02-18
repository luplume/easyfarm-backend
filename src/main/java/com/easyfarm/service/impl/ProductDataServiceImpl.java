package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.ProductData;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.vo.ProductDataVo;
import com.easyfarm.mapper.ProductDataMapper;
import com.easyfarm.service.IProductDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductDataServiceImpl extends ServiceImpl<ProductDataMapper, ProductData> implements IProductDataService {

    @Autowired
    private ProductDataMapper productDataMapper;

    @Override
    public IPage<ProductDataVo> getProductDataByPage(ProductDataQueryReq queryReq) {
        Page<ProductDataVo> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        return productDataMapper.selectProductDataByPage(page, queryReq);
    }

    @Override
    public ProductDataVo getProductDataById(Integer id) {
        return productDataMapper.selectProductDataById(id);
    }
}
