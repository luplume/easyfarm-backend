package com.easyfarm.service;

import com.easyfarm.entity.dto.OrderDetailCreateReq;
import com.easyfarm.entity.dto.OrderDetailQueryReq;
import com.easyfarm.entity.dto.OrderDetailUpdateReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface IOrderDetailService {

    /**
     * 获取订单详情列表
     * @param orderDetailQueryReq 查询参数
     * @return 订单详情列表
     */
    IPage<OrderDetailVO> getOrderDetailsByPage(OrderDetailQueryReq orderDetailQueryReq);

    /**
     * 根据ID获取订单详情
     * @param id 订单详情ID
     * @return 订单详情
     */
    OrderDetailVO getOrderDetailById(Integer id);

    /**
     * 创建订单详情
     * @param orderDetailCreateReq 创建参数
     */
    void createOrderDetail(OrderDetailCreateReq orderDetailCreateReq);

    /**
     * 更新订单详情
     * @param orderDetailUpdateReq 更新参数
     */
    void updateOrderDetail(OrderDetailUpdateReq orderDetailUpdateReq);

    /**
     * 删除订单详情
     * @param id 订单详情ID
     */
    void deleteOrderDetail(Integer id);
}
