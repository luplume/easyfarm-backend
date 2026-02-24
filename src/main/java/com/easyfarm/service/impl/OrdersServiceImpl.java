package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Orders;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.service.IOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersService {

    @Override
    public IPage<OrdersVO> getOrdersPage(OrdersQueryReq queryReq) {
        Page<OrdersVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        IPage<OrdersVO> result = baseMapper.selectOrdersPage(page, queryReq);
        return result;
    }

    @Override
    public List<OrderDetailVO> getOrderDetailsByOrderId(Integer orderId) {
        return baseMapper.selectOrderDetailsByOrderId(orderId);
    }

    @Override
    public OrdersVO getOrderDetailById(Integer id) {
        OrdersVO ordersVO = baseMapper.selectOrderDetailById(id);
        if (ordersVO != null) {
            ordersVO.setOrderDetails(baseMapper.selectOrderDetailsByOrderId(id));
        }
        return ordersVO;
    }
}
