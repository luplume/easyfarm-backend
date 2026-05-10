package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Shop;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.vo.HotProductVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.entity.vo.ShopStatsVO;
import com.easyfarm.entity.vo.ShopVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 店铺信息表 Mapper 接口
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {

    IPage<ShopVO> selectShopVOPage(IPage<ShopVO> page, @Param("queryReq") ShopQueryReq queryReq);

    ShopVO selectShopVOById(@Param("id") Integer id);

    ShopVO selectShopVOByFarmerId(@Param("farmerId") Integer farmerId);

    ShopStatsVO selectShopStatsByFarmerId(@Param("farmerId") Integer farmerId);

    List<HotProductVO> selectHotProductsByFarmerId(@Param("farmerId") Integer farmerId, @Param("limit") Integer limit);

    List<OrdersVO> selectRecentOrdersByFarmerId(@Param("farmerId") Integer farmerId, @Param("limit") Integer limit);
}
