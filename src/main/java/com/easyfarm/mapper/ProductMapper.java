package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.ProductVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 商品信息表 Mapper 接口
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    IPage<ProductVO> selectProductPage(
            IPage<ProductVO> page,
            @Param("queryReq") ProductQueryReq queryReq
    );

    String selectMaxProductCodeByPrefix(@Param("prefix") String prefix);

    Integer countOnSaleByFarmerId(@Param("farmerId") Integer farmerId);
}
