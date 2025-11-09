package com.easyfarm.mapper;

import com.easyfarm.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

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

}
