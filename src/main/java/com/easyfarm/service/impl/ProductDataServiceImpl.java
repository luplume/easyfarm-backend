package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.ProductData;
import com.easyfarm.entity.dto.ProductDataCreateReq;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.dto.ProductDataUpdateReq;
import com.easyfarm.entity.vo.ProductDataVo;
import com.easyfarm.mapper.ProductDataMapper;
import com.easyfarm.service.IProductDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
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
        ProductData productData = getById(id);
        if (productData == null) {
            throw new BusinessException(201, "商品数据不存在");
        }
        return productDataMapper.selectProductDataById(id);
    }

    @Override
    public void createProductData(ProductDataCreateReq createReq) throws BusinessException {
        ProductData productData = new ProductData();
        BeanUtils.copyProperties(createReq, productData);
        save(productData);
    }

    @Override
    public void updateProductData(ProductDataUpdateReq updateReq) throws BusinessException {
        ProductData existingProductData = getById(updateReq.getId());
        if (existingProductData == null) {
            throw new BusinessException(201, "商品数据不存在");
        }

        BeanUtils.copyProperties(updateReq, existingProductData, "id");
        updateById(existingProductData);
    }

    @Override
    public void deleteProductData(Integer id) throws BusinessException {
        ProductData productData = getById(id);
        if (productData == null) {
            throw new BusinessException(201, "商品数据不存在");
        }
        removeById(id);
    }
}
