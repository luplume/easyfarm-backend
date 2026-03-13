package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Address;
import com.easyfarm.entity.dto.AddressQueryReq;
import com.easyfarm.entity.vo.AddressVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    IPage<AddressVo> selectAddressPage(Page<AddressVo> page, @Param("req") AddressQueryReq req);
}