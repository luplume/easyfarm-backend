package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.*;
import com.easyfarm.entity.dto.OrderCreateReq;
import com.easyfarm.entity.dto.OrderDetailCreateReq;
import com.easyfarm.entity.dto.OrderUpdateReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.vo.OrderDetailVO;
import com.easyfarm.entity.vo.OrderStatsVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.mapper.OrderDetailMapper;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.mapper.ProductDataMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.service.ICartService;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IOrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.security.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersService {

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private IConsumerService consumerService;

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ICartService cartService;
    
    @Autowired
    private ProductDataMapper productDataMapper;

    @Override
    public IPage<OrdersVO> getOrdersPage(OrdersQueryReq queryReq) {
        Integer userId = UserContext.getUserId();
        applyRoleBasedFilter(queryReq, userId);
        
        Page<OrdersVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        return baseMapper.selectOrdersPage(page, queryReq);
    }

    /**
     * 根据用户角色过滤订单
     * @param queryReq 查询参数
     * @param userId 用户ID
     */
    private void applyRoleBasedFilter(OrdersQueryReq queryReq, Integer userId) {
        if (userId == null) {
            queryReq.setConsumerId(-1);
            return;
        }

        List<Integer> roleIds = getUserRoleIds(userId);

        if (roleIds.contains(Constants.ROLE_SUPER_ID) || roleIds.contains(Constants.ROLE_ADMIN_ID)) {
            return;
        }

        boolean hasFarmerRole = roleIds.contains(Constants.ROLE_FARMER_ID);
        boolean hasConsumerRole = roleIds.contains(Constants.ROLE_CONSUMER_ID);

        if (Constants.ROLE_FARMER_CODE.equals(queryReq.getCurrentRole()) && hasFarmerRole) {
            Integer farmerId = getFarmerIdByUserId(userId);
            if (farmerId != null) {
                queryReq.setFarmerId(farmerId);
            } else {
                queryReq.setFarmerId(-1);
            }
            return;
        }

        if (Constants.ROLE_CONSUMER_CODE.equals(queryReq.getCurrentRole()) && hasConsumerRole) {
            Integer consumerId = getConsumerIdByUserId(userId);
            if (consumerId != null) {
                queryReq.setConsumerId(consumerId);
            } else {
                queryReq.setConsumerId(-1);
            }
            return;
        }

        if (hasFarmerRole && hasConsumerRole) {
            Integer consumerId = getConsumerIdByUserId(userId);
            if (consumerId != null) {
                queryReq.setConsumerId(consumerId);
            } else {
                queryReq.setConsumerId(-1);
            }
            return;
        }

        if (hasFarmerRole) {
            Integer farmerId = getFarmerIdByUserId(userId);
            if (farmerId != null) {
                queryReq.setFarmerId(farmerId);
            } else {
                queryReq.setFarmerId(-1);
            }
            return;
        }

        if (hasConsumerRole) {
            Integer consumerId = getConsumerIdByUserId(userId);
            if (consumerId != null) {
                queryReq.setConsumerId(consumerId);
            } else {
                queryReq.setConsumerId(-1);
            }
            return;
        }

        queryReq.setConsumerId(-1);
    }

    /**
     * 获取用户角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    private List<Integer> getUserRoleIds(Integer userId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
               .select(UserRole::getRoleId);
        return userRoleService.list(wrapper)
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    /**
     * 获取农户ID
     * @param userId 用户ID
     * @return 农户ID
     */
    private Integer getFarmerIdByUserId(Integer userId) {
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Farmer::getUserId, userId)
               .select(Farmer::getId);
        Farmer farmer = farmerService.getOne(wrapper);
        return farmer != null ? farmer.getId() : null;
    }

    /**
     * 获取消费者ID
     * @param userId 用户ID
     * @return 消费者ID
     */
    private Integer getConsumerIdByUserId(Integer userId) {
        LambdaQueryWrapper<Consumer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consumer::getUserId, userId)
               .select(Consumer::getId);
        Consumer consumer = consumerService.getOne(wrapper);
        return consumer != null ? consumer.getId() : null;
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
    public OrderStatsVO getOrderStats() {
        Integer userId = UserContext.getUserId();
        Integer consumerId = null;
        Integer farmerId = null;
        boolean isAdmin = false;
        
        if (userId != null) {
            List<Integer> roleIds = getUserRoleIds(userId);
            isAdmin = roleIds.contains(Constants.ROLE_SUPER_ID) || roleIds.contains(Constants.ROLE_ADMIN_ID);
            
            if (!isAdmin) {
                if (roleIds.contains(Constants.ROLE_FARMER_ID)) {
                    farmerId = getFarmerIdByUserId(userId);
                }
                if (roleIds.contains(Constants.ROLE_CONSUMER_ID)) {
                    consumerId = getConsumerIdByUserId(userId);
                }
            }
        }
        
        OrderStatsVO result = new OrderStatsVO();
        
        if (isAdmin) {
            OrderStatsVO adminStats = baseMapper.selectAdminOrderStats();
            if (adminStats != null) {
                result.setUnpaid(adminStats.getUnpaid());
                result.setUnshipped(adminStats.getUnshipped());
                result.setShipped(adminStats.getShipped());
                result.setReview(adminStats.getReview());
                result.setRefund(adminStats.getRefund());
            }
            return result;
        }
        
        if (consumerId != null) {
            OrderStatsVO consumerStats = baseMapper.selectConsumerOrderStats(consumerId);
            if (consumerStats != null) {
                result.setConsumerUnpaid(consumerStats.getConsumerUnpaid());
                result.setConsumerUnshipped(consumerStats.getConsumerUnshipped());
                result.setConsumerShipped(consumerStats.getConsumerShipped());
                result.setConsumerReview(consumerStats.getConsumerReview());
                result.setConsumerRefund(consumerStats.getConsumerRefund());
            }
        }
        
        if (farmerId != null) {
            OrderStatsVO farmerStats = baseMapper.selectFarmerOrderStats(farmerId);
            if (farmerStats != null) {
                result.setFarmerUnpaid(farmerStats.getFarmerUnpaid());
                result.setFarmerUnshipped(farmerStats.getFarmerUnshipped());
                result.setFarmerShipped(farmerStats.getFarmerShipped());
                result.setFarmerReview(farmerStats.getFarmerReview());
                result.setFarmerRefund(farmerStats.getFarmerRefund());
            }
        }
        
        result.setUnpaid(sum(result.getConsumerUnpaid(), result.getFarmerUnpaid()));
        result.setUnshipped(sum(result.getConsumerUnshipped(), result.getFarmerUnshipped()));
        result.setShipped(sum(result.getConsumerShipped(), result.getFarmerShipped()));
        result.setReview(sum(result.getConsumerReview(), result.getFarmerReview()));
        result.setRefund(sum(result.getConsumerRefund(), result.getFarmerRefund()));
        
        return result;
    }
    
    private Integer sum(Integer a, Integer b) {
        return (a != null ? a : 0) + (b != null ? b : 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createOrder(OrderCreateReq orderCreateReq) {
        for (OrderDetailCreateReq detailReq : orderCreateReq.getOrderDetails()) {
            Product product = productMapper.selectById(detailReq.getProductId());
            if (product == null) {
                throw new BusinessException(201, "商品不存在: " + detailReq.getProductId());
            }
            if (product.getStock() < detailReq.getQuantity()) {
                throw new BusinessException(201, "商品库存不足: " + product.getProductName());
            }
        }
        
        Orders order = new Orders();
        BeanUtils.copyProperties(orderCreateReq, order);
        
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            String orderNo = generateOrderNo();
            order.setOrderNo(orderNo);
        }
        
        if (order.getStatus() == null) {
            order.setStatus(Constants.ORDER_STATUS_PENDING_PAYMENT);
        }
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        save(order);
        
        if (orderCreateReq.getOrderDetails() != null && !orderCreateReq.getOrderDetails().isEmpty()) {
            for (OrderDetailCreateReq detailReq : orderCreateReq.getOrderDetails()) {
                OrderDetail detail = new OrderDetail();
                BeanUtils.copyProperties(detailReq, detail);
                detail.setOrderId(order.getId());
                orderDetailMapper.insert(detail);
                
                Product product = productMapper.selectById(detailReq.getProductId());
                product.setStock(product.getStock() - detailReq.getQuantity());
                product.setUpdatedTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
        }
        
        if (orderCreateReq.getCartIds() != null && !orderCreateReq.getCartIds().isEmpty()) {
            cartService.removeByIds(orderCreateReq.getCartIds());
        }
        
        return order.getId();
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

        List<OrderDetail> orderDetails = orderDetailMapper.selectList(
            new LambdaQueryWrapper<OrderDetail>()
                .eq(OrderDetail::getOrderId, id)
        );
        for (OrderDetail detail : orderDetails) {
            productDataMapper.incrementSalesVolume(detail.getProductId(), detail.getQuantity());
        }
    }

    @Override
    public void payOrder(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (!order.getStatus().equals(Constants.ORDER_STATUS_PENDING_PAYMENT)) {
            throw new BusinessException(201, "只有待支付的订单可以支付");
        }
        order.setStatus(Constants.ORDER_STATUS_PENDING_SHIP);
        order.setPayTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void refundOrder(Integer id) {
        Orders order = this.getById(id);
        if (order == null) {
            throw new BusinessException(201, "订单不存在");
        }
        if (order.getStatus().equals(Constants.ORDER_STATUS_PENDING_PAYMENT) || 
            order.getStatus().equals(Constants.ORDER_STATUS_CANCELLED) ||
            order.getStatus().equals(Constants.ORDER_STATUS_REFUNDED)) {
            throw new BusinessException(201, "该订单状态不支持退款");
        }
        order.setStatus(Constants.ORDER_STATUS_REFUNDED);
        order.setUpdatedTime(LocalDateTime.now());
        this.updateById(order);
    }

    private String generateOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 9000) + 1000;
        return "ORD" + timestamp + random;
    }
}
