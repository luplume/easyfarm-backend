package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.ProductCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.ProductCategoryQueryReq;
import com.easyfarm.entity.vo.ProductCategoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品分类表 Mapper 接口
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {

    IPage<ProductCategoryVO> selectCategoryPage(
            IPage<ProductCategoryVO> page,
            @Param("queryReq") ProductCategoryQueryReq queryReq
    );
}
