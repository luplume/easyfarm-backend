package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.Orders;
import com.easyfarm.entity.dto.OrderCreateReq;
import com.easyfarm.entity.dto.OrderUpdateReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.service.IOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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

    @Override
    public void createOrder(OrderCreateReq orderCreateReq) {
        Orders order = new Orders();
        BeanUtils.copyProperties(orderCreateReq, order);
        if (order.getStatus() == null) {
            order.setStatus(Constants.ORDER_STATUS_PENDING_PAYMENT);
        }
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        save(order);
    }

    @Override
    public void updateOrder(OrderUpdateReq orderUpdateReq) {
        Orders existingOrder = getById(orderUpdateReq.getId());
        if (existingOrder == null) {
            throw new BusinessException(201, "订单不存在");
        }
        BeanUtils.copyProperties(orderUpdateReq, existingOrder, "id", "createdTime");
        existingOrder.setUpdatedTime(LocalDateTime.now());
        updateById(existingOrder);
    }

    @Override
    public void deleteOrder(Integer id) {
        Orders order = getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        removeById(id);
    }

    @Override
    public void cancelOrder(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (!order.getStatus().equals(Constants.ORDER_STATUS_PENDING_PAYMENT) 
            && !order.getStatus().equals(Constants.ORDER_STATUS_PENDING_SHIP)) {
            throw new BusinessException(201, "只有待支付或待发货的订单可以取消");
        }
        order.setStatus(Constants.ORDER_STATUS_CANCELLED);
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void shipOrder(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (!order.getStatus().equals(Constants.ORDER_STATUS_PENDING_SHIP)) {
            throw new BusinessException(201, "只有待发货的订单可以发货");
        }
        order.setStatus(Constants.ORDER_STATUS_SHIPPED);
        order.setShipTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void cancelShip(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (!order.getStatus().equals(Constants.ORDER_STATUS_SHIPPED)) {
            throw new BusinessException(201, "只有已发货的订单可以取消发货");
        }
        order.setStatus(Constants.ORDER_STATUS_PENDING_SHIP);
        order.setShipTime(null);
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void confirmReceive(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (!order.getStatus().equals(Constants.ORDER_STATUS_SHIPPED)) {
            throw new BusinessException(201, "只有已发货的订单可以确认收货");
        }
        order.setStatus(Constants.ORDER_STATUS_COMPLETED);
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }
}
