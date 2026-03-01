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
     * @param userId 当前登录用户ID（用于权限过滤）
     * @return 商品列表
     */
    IPage<ProductVO> getProductPage(ProductQueryReq queryReq, Integer userId);

    /**
     * 新增商品（自动生成产品编号，自动设置农户和店铺归属）
     * @param product 商品信息
     * @param userId 当前登录用户ID
     * @return 是否成功
     */
    boolean addProduct(Product product, Integer userId);
}
