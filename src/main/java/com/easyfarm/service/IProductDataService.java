package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.ProductData;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.ProductDataCreateReq;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.dto.ProductDataUpdateReq;
import com.easyfarm.entity.vo.ProductDataVo;

public interface IProductDataService extends IService<ProductData> {

    /**
     * 分页查询商品数据列表
     * @param queryReq 查询参数
     * @return 商品数据列表
     */
    IPage<ProductDataVo> getProductDataByPage(ProductDataQueryReq queryReq);

    /**
     * 根据ID查询商品数据信息
     * @param id 商品数据ID
     * @return 商品数据信息
     */
    ProductDataVo getProductDataById(Integer id);

    /**
     * 创建商品数据
     * @param createReq 创建参数
     */
    void createProductData(ProductDataCreateReq createReq) throws BusinessException;

    /**
     * 更新商品数据
     * @param updateReq 更新参数
     */
    void updateProductData(ProductDataUpdateReq updateReq) throws BusinessException;

    /**
     * 删除商品数据
     * @param id 商品数据ID
     */
    void deleteProductData(Integer id) throws BusinessException;
}
