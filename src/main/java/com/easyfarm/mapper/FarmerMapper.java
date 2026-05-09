package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.dto.FarmerQueryReq;
import com.easyfarm.entity.vo.FarmerVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FarmerMapper extends BaseMapper<Farmer> {

    IPage<FarmerVo> selectFarmerPage(Page<FarmerVo> page, @Param("req") FarmerQueryReq req);

    Integer countByStatus(@Param("status") Integer status);
}
