package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.OrderCreateReq;
import com.easyfarm.entity.dto.OrderUpdateReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrderStatsVO;
import com.easyfarm.entity.vo.OrdersVO;

import java.util.List;

public interface IOrdersService extends IService<Orders> {

    /**
     * 分页查询订单列表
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
     * 获取订单统计
     * @return 订单统计
     */
    OrderStatsVO getOrderStats();

    /**
     * 创建订单
     * @param orderCreateReq 创建参数
     * @return 订单ID
     */
    Integer createOrder(OrderCreateReq orderCreateReq) throws BusinessException;

    /**
     * 更新订单
     * @param orderUpdateReq 更新参数
     */
    void updateOrder(OrderUpdateReq orderUpdateReq) throws BusinessException;

    /**
     * 删除订单
     * @param id 订单id
     */
    void deleteOrder(Integer id) throws BusinessException;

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
     * 取消发货
     * @param id 订单id
     */
    void cancelShip(Integer id);

    /**
     * 确认收货
     * @param id 订单id
     */
    void confirmReceive(Integer id);

    /**
     * 支付订单
     * @param id 订单id
     */
    void payOrder(Integer id);

    /**
     * 申请退款
     * @param id 订单id
     */
    void refundOrder(Integer id);
}
