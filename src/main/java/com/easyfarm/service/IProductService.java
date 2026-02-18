package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Product;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.ProductVO;

/**
 * 商品服务接口
 */
public interface IProductService extends IService<Product> {

    /**
     * 分页查询商品列表
     * @param queryReq 查询请求参数
     * @return 商品列表
     */
    IPage<ProductVO> getProductPage(ProductQueryReq queryReq);
}
