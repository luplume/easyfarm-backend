package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Product;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.ProductCreateReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.dto.ProductUpdateReq;
import com.easyfarm.entity.vo.ProductVO;

public interface IProductService extends IService<Product> {

    /**
     * 分页查询商品列表
     * @param queryReq 查询请求参数
     * @return 商品列表
     */
    IPage<ProductVO> getProductPage(ProductQueryReq queryReq);

    /**
     * 根据ID查询商品信息
     * @param id 商品ID
     * @return 商品信息
     */
    ProductVO getProductById(Integer id);

    /**
     * 创建商品
     * @param productCreateReq 创建参数
     */
    void createProduct(ProductCreateReq productCreateReq) throws BusinessException;

    /**
     * 更新商品信息
     * @param productUpdateReq 更新参数
     */
    void updateProduct(ProductUpdateReq productUpdateReq) throws BusinessException;

    /**
     * 删除商品
     * @param id 商品ID
     */
    void deleteProduct(Integer id) throws BusinessException;
}
