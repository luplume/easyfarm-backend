package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.ShoppingCart;
import com.easyfarm.entity.dto.CartQueryReq;
import com.easyfarm.entity.vo.CartVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CartMapper extends BaseMapper<ShoppingCart> {

    IPage<CartVo> selectCartPage(Page<CartVo> page, @Param("req") CartQueryReq req);
}
