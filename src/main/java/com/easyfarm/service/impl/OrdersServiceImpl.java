package com.easyfarm.service.impl;

import com.easyfarm.entity.Orders;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.service.IOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现类
 */
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersService {

}
