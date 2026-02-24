package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrdersVO;

import java.util.List;

public interface IOrdersService extends IService<Orders> {
    IPage<OrdersVO> getOrdersPage(OrdersQueryReq queryReq);

    List<OrderDetailVO> getOrderDetailsByOrderId(Integer orderId);

    OrdersVO getOrderDetailById(Integer id);
}
