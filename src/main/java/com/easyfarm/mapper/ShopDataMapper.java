package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.ShopData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.ShopDataQueryReq;
import com.easyfarm.entity.vo.ShopDataVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ShopDataMapper extends BaseMapper<ShopData> {

    IPage<ShopDataVo> selectShopDataByPage(IPage<ShopDataVo> page, @Param("queryReq") ShopDataQueryReq queryReq);

    ShopDataVo selectShopDataById(Integer id);
}
