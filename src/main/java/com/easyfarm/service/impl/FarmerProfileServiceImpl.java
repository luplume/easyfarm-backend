package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.Shop;
import com.easyfarm.entity.User;
import com.easyfarm.entity.dto.FarmerAuthReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.FarmerApplyProgressVO;
import com.easyfarm.entity.vo.FarmerProfileVO;
import com.easyfarm.entity.vo.FarmerVo;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.entity.vo.ProductVO;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.OrdersMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IFarmerProfileService;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IProductService;
import com.easyfarm.service.IUserService;
import org.springframework.util.StringUtils;
import com.easyfarm.service.IShopService;
import com.easyfarm.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class FarmerProfileServiceImpl implements IFarmerProfileService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FarmerMapper farmerMapper;

    @Autowired
    private IShopService shopService;

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private IProductService productService;

    @Autowired
    private IOrdersService ordersService;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private IUserService userService;

    @Override
    public FarmerProfileVO getProfile() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

        Farmer farmer = farmerMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        FarmerProfileVO profile = new FarmerProfileVO();
        profile.setUserId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setPhone(user.getPhone());
        profile.setEmail(user.getEmail());
        profile.setAvatar(user.getAvatar());
        profile.setCreatedTime(user.getCreatedTime());

        if (farmer != null) {
            profile.setFarmerId(farmer.getId());
            profile.setRealName(farmer.getRealName());
            profile.setProvince(farmer.getProvince());
            profile.setCity(farmer.getCity());
            profile.setDistrict(farmer.getDistrict());
            profile.setDetailAddress(farmer.getDetailAddress());
            profile.setAuthStatus(farmer.getStatus());
            profile.setAuthStatusDesc(getAuthStatusDesc(farmer.getStatus()));
            profile.setAuthTime(farmer.getAuthTime());

            Shop shop = shopService.getOne(
                    new LambdaQueryWrapper<Shop>()
                            .eq(Shop::getFarmerId, farmer.getId())
            );

            if (shop != null) {
                profile.setShopId(shop.getId());
                profile.setShopName(shop.getShopName());
                profile.setShopLogo(shop.getAvatar());
                profile.setShopIntro(shop.getDescription());
                profile.setShopStatus(shop.getStatus());
                if (StringUtils.hasText(shop.getProvince())) {
                    profile.setProvince(shop.getProvince());
                }
                if (StringUtils.hasText(shop.getCity())) {
                    profile.setCity(shop.getCity());
                }
                if (StringUtils.hasText(shop.getDistrict())) {
                    profile.setDistrict(shop.getDistrict());
                }
                if (StringUtils.hasText(shop.getDetailAddress())) {
                    profile.setDetailAddress(shop.getDetailAddress());
                }
            }

            YearMonth currentMonth = YearMonth.now();
            LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);

            BigDecimal monthSales = ordersMapper.sumTotalAmountByFarmerIdAndTimeRange(farmer.getId(), startOfMonth, endOfMonth);
            profile.setMonthSales(monthSales != null ? monthSales : BigDecimal.ZERO);

            Integer monthOrders = ordersMapper.countByFarmerIdAndTimeRange(farmer.getId(), startOfMonth, endOfMonth);
            profile.setMonthOrders(monthOrders != null ? monthOrders : 0);

            Integer pendingOrders = ordersMapper.countPendingOrdersByFarmerId(farmer.getId());
            profile.setPendingOrders(pendingOrders != null ? pendingOrders : 0);

            Integer onSaleProducts = productMapper.countOnSaleByFarmerId(farmer.getId());
            profile.setOnSaleProducts(onSaleProducts != null ? onSaleProducts : 0);
        } else {
            profile.setAuthStatus(Constants.FARMER_STATUS_PENDING);
            profile.setAuthStatusDesc(getAuthStatusDesc(Constants.FARMER_STATUS_PENDING));
            profile.setMonthSales(BigDecimal.ZERO);
            profile.setMonthOrders(0);
            profile.setPendingOrders(0);
            profile.setOnSaleProducts(0);
        }

        return profile;
    }

    @Override
    public FarmerVo getFarmerInfo() {
        return farmerService.getCurrentFarmer();
    }

    @Override
    public void updateFarmerAuth(FarmerAuthReq farmerAuthReq) {
        farmerService.auth(farmerAuthReq);
    }

    @Override
    public IPage<OrdersVO> getMyOrders(OrdersQueryReq ordersQueryReq) {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        Farmer farmer = farmerMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (farmer == null) {
            throw new BusinessException(201, "农户信息不存在");
        }

        ordersQueryReq.setFarmerId(farmer.getId());
        return ordersService.getOrdersPage(ordersQueryReq);
    }

    @Override
    public IPage<ProductVO> getMyProducts(ProductQueryReq productQueryReq) {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        Farmer farmer = farmerMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (farmer == null) {
            throw new BusinessException(201, "农户信息不存在");
        }

        productQueryReq.setFarmerId(farmer.getId());
        return productService.getProductPage(productQueryReq);
    }

    @Override
    public FarmerApplyProgressVO getApplyProgress() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        Farmer farmer = farmerMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (farmer == null) {
            throw new BusinessException(201, "暂无入驻申请记录");
        }

        FarmerApplyProgressVO progress = new FarmerApplyProgressVO();
        progress.setFarmerId(farmer.getId());
        progress.setRealName(farmer.getRealName());
        progress.setStatus(farmer.getStatus());
        progress.setStatusDesc(getAuthStatusDesc(farmer.getStatus()));
        progress.setRemark(farmer.getRemark());
        progress.setAuthTime(farmer.getAuthTime());
        progress.setCreatedTime(farmer.getCreatedTime());

        if (farmer.getProvince() != null && farmer.getCity() != null && farmer.getDistrict() != null) {
            progress.setRegion(farmer.getProvince() + farmer.getCity() + farmer.getDistrict());
        }

        Shop shop = shopService.getOne(
                new LambdaQueryWrapper<Shop>()
                        .eq(Shop::getFarmerId, farmer.getId())
        );

        if (shop != null) {
            progress.setShopName(shop.getShopName());
            progress.setShopAvatar(shop.getAvatar());
            progress.setShopCode("FR" + String.format("%010d", shop.getId()));
        }

        List<FarmerApplyProgressVO.TimelineItem> timeline = buildTimeline(farmer);
        progress.setTimeline(timeline);

        return progress;
    }

    private List<FarmerApplyProgressVO.TimelineItem> buildTimeline(Farmer farmer) {
        List<FarmerApplyProgressVO.TimelineItem> timeline = new ArrayList<>();
        
        FarmerApplyProgressVO.TimelineItem item1 = new FarmerApplyProgressVO.TimelineItem();
        item1.setName("提交申请");
        item1.setDesc("您已成功提交入驻申请，资料完整");
        item1.setTime(farmer.getCreatedTime());
        item1.setCompleted(true);
        timeline.add(item1);

        if (farmer.getStatus() >= 1) {
            FarmerApplyProgressVO.TimelineItem item2 = new FarmerApplyProgressVO.TimelineItem();
            item2.setName("资料初审");
            item2.setDesc("平台工作人员正在审核您的身份信息");
            item2.setCompleted(farmer.getStatus() >= 2);
            timeline.add(item2);
        }

        if (farmer.getStatus() >= 1) {
            FarmerApplyProgressVO.TimelineItem item3 = new FarmerApplyProgressVO.TimelineItem();
            item3.setName("资质复核");
            item3.setDesc("正在核验您的经营资质与产地信息");
            item3.setCompleted(farmer.getStatus() >= 2);
            timeline.add(item3);
        }

        if (farmer.getStatus() == 2) {
            FarmerApplyProgressVO.TimelineItem item4 = new FarmerApplyProgressVO.TimelineItem();
            item4.setName("审核通过");
            item4.setDesc("恭喜！您已成为平台认证农户，可以开始发布商品了");
            item4.setTime(farmer.getAuthTime());
            item4.setCompleted(true);
            timeline.add(item4);
        } else if (farmer.getStatus() == 3) {
            FarmerApplyProgressVO.TimelineItem item4 = new FarmerApplyProgressVO.TimelineItem();
            item4.setName("审核失败");
            item4.setDesc(farmer.getRemark() != null ? farmer.getRemark() : "审核未通过，请修改后重新提交");
            item4.setTime(farmer.getAuthTime());
            item4.setCompleted(true);
            timeline.add(item4);
        }

        return timeline;
    }

    private String getAuthStatusDesc(Integer status) {
        if (status == null) {
            return "未认证";
        }
        switch (status) {
            case 0:
                return "未认证";
            case 1:
                return "待审核";
            case 2:
                return "已认证";
            case 3:
                return "认证失败";
            case 4:
                return "已禁用";
            default:
                return "未知状态";
        }
    }
}
