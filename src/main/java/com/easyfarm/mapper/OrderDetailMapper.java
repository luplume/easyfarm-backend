package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.OrderDetail;
import com.easyfarm.entity.dto.OrderDetailQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {

    IPage<OrderDetailVO> selectOrderDetailPage(Page<OrderDetailVO> page, @Param("req") OrderDetailQueryReq req);

    OrderDetailVO selectOrderDetailById(@Param("id") Integer id);
}
