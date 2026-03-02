package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrdersVO;

import java.util.List;

public interface IOrdersService extends IService<Orders> {

    /**
     * 获取订单列表
     * @param queryReq 查询参数
     * @return 订单列表
     */
    IPage<OrdersVO> getOrdersPage(OrdersQueryReq queryReq);

    /**
     * 获取订单详情列表
     * @param orderId 订单id
     * @return 订单详情列表
     */
    List<OrderDetailVO> getOrderDetailsByOrderId(Integer orderId);

    /**
     * 获取订单详情
     * @param id 订单id
     * @return 订单详情
     */
    OrdersVO getOrderDetailById(Integer id);

    /**
     * 取消订单
     * @param id 订单id
     */
    void cancelOrder(Integer id);

    /**
     * 发货
     * @param id 订单id
     */
    void shipOrder(Integer id);

    /**
     * 确认收货
     * @param id 订单id
     */
    void cancelShip(Integer id);

    /**
     * 确认收货
     * @param id 订单id
     */
    void confirmReceive(Integer id);
}
