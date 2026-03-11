package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.OrderDetail;
import com.easyfarm.entity.dto.OrderDetailCreateReq;
import com.easyfarm.entity.dto.OrderDetailQueryReq;
import com.easyfarm.entity.dto.OrderDetailUpdateReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.mapper.OrderDetailMapper;
import com.easyfarm.service.IOrderDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailMapper, OrderDetail> implements IOrderDetailService {

    @Override
    public IPage<OrderDetailVO> getOrderDetailsByPage(OrderDetailQueryReq orderDetailQueryReq) {
        Page<OrderDetailVO> page = new Page<>(orderDetailQueryReq.getCurrent(), orderDetailQueryReq.getSize());
        return baseMapper.selectOrderDetailPage(page, orderDetailQueryReq);
    }

    @Override
    public OrderDetailVO getOrderDetailById(Integer id) {
        OrderDetailVO orderDetailVO = baseMapper.selectOrderDetailById(id);
        if (orderDetailVO == null) {
            throw new BusinessException(201, "订单明细不存在");
        }
        return orderDetailVO;
    }

    @Override
    public void createOrderDetail(OrderDetailCreateReq orderDetailCreateReq) {
        OrderDetail orderDetail = new OrderDetail();
        BeanUtils.copyProperties(orderDetailCreateReq, orderDetail);
        save(orderDetail);
    }

    @Override
    public void updateOrderDetail(OrderDetailUpdateReq orderDetailUpdateReq) {
        OrderDetail existingOrderDetail = getById(orderDetailUpdateReq.getId());
        if (existingOrderDetail == null) {
            throw new BusinessException(201, "订单明细不存在");
        }
        BeanUtils.copyProperties(orderDetailUpdateReq, existingOrderDetail, "id", "orderId", "productId");
        updateById(existingOrderDetail);
    }

    @Override
    public void deleteOrderDetail(Integer id) {
        OrderDetail orderDetail = getById(id);
        if (orderDetail == null) {
            throw new BusinessException(201, "订单明细不存在");
        }
        removeById(id);
    }
}
