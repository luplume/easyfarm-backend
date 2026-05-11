package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.ProductData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.ProductDataQueryReq;
import com.easyfarm.entity.vo.ProductDataVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductDataMapper extends BaseMapper<ProductData> {

    IPage<ProductDataVo> selectProductDataByPage(IPage<ProductDataVo> page, @Param("queryReq") ProductDataQueryReq queryReq);

    ProductDataVo selectProductDataById(Integer id);

    void incrementSalesVolume(@Param("productId") Integer productId, @Param("quantity") Integer quantity);
}
