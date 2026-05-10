package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.Shop;
import com.easyfarm.entity.dto.ShopCreateReq;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.dto.ShopUpdateReq;
import com.easyfarm.entity.vo.HotProductVO;
import com.easyfarm.entity.vo.ShopStatsVO;
import com.easyfarm.entity.vo.ShopVO;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.mapper.ShopMapper;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.security.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Autowired
    @Lazy
    private IFarmerService farmerService;

    @Autowired
    private IFileStorageService fileStorageService;

    @Override
    public IPage<ShopVO> getShopPage(ShopQueryReq queryReq) {
        Page<ShopVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        return baseMapper.selectShopVOPage(page, queryReq);
    }

    @Override
    public ShopVO getShopById(Integer id) {
        return baseMapper.selectShopVOById(id);
    }

    @Override
    public ShopVO getShopByFarmerId(Integer farmerId) {
        return baseMapper.selectShopVOByFarmerId(farmerId);
    }

    @Override
    public ShopVO getMyShop() {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        ShopVO shop = baseMapper.selectShopVOByFarmerId(farmer.getId());
        return shop;
    }

    @Override
    public ShopStatsVO getMyShopStats() {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        ShopStatsVO stats = baseMapper.selectShopStatsByFarmerId(farmer.getId());
        if (stats == null) {
            stats = new ShopStatsVO();
            stats.setTotalSales(BigDecimal.ZERO);
            stats.setTotalOrders(0);
            stats.setTotalProducts(0);
            stats.setMonthlySales(BigDecimal.ZERO);
            stats.setMonthlyOrders(0);
        }
        return stats;
    }

    @Override
    public List<HotProductVO> getMyHotProducts(Integer limit) {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        return baseMapper.selectHotProductsByFarmerId(farmer.getId(), limit);
    }

    @Override
    public List<OrdersVO> getMyRecentOrders(Integer limit) {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        return baseMapper.selectRecentOrdersByFarmerId(farmer.getId(), limit);
    }

    @Override
    public void createShop(ShopCreateReq shopCreateReq) {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Shop::getFarmerId, farmer.getId());
        Shop existingShop = getOne(queryWrapper);
        if (existingShop != null) {
            throw new BusinessException(201, "您已有店铺，不能重复创建");
        }

        Shop shop = new Shop();
        BeanUtils.copyProperties(shopCreateReq, shop);
        shop.setFarmerId(farmer.getId());
        shop.setStatus(1);
        shop.setOpenTime(LocalDateTime.now());
        shop.setCreatedTime(LocalDateTime.now());
        shop.setUpdatedTime(LocalDateTime.now());
        save(shop);
    }

    @Override
    public void updateShop(ShopUpdateReq shopUpdateReq) {
        Shop existingShop = getById(shopUpdateReq.getId());
        if (existingShop == null) {
            throw new BusinessException(201, "店铺不存在");
        }

        if (StringUtils.hasText(existingShop.getAvatar())
                && !existingShop.getAvatar().equals(shopUpdateReq.getAvatar())) {
            fileStorageService.deleteFile(existingShop.getAvatar());
        }

        Shop shop = new Shop();
        BeanUtils.copyProperties(shopUpdateReq, shop);
        shop.setUpdatedTime(LocalDateTime.now());
        updateById(shop);
    }

    @Override
    public void toggleStatus(Integer status) {
        Integer userId = UserContext.getUserId();

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        Shop shop = getOne(new LambdaQueryWrapper<Shop>().eq(Shop::getFarmerId, farmer.getId()));
        if (shop == null) {
            throw new BusinessException(201, "店铺不存在");
        }

        shop.setStatus(status);
        shop.setUpdatedTime(LocalDateTime.now());
        updateById(shop);
    }

    @Override
    public void deleteShop(Integer id) {
        Shop shop = getById(id);
        if (shop == null) {
            throw new BusinessException(201, "店铺不存在");
        }

        if (StringUtils.hasText(shop.getAvatar())) {
            fileStorageService.deleteFile(shop.getAvatar());
        }

        removeById(id);
    }
}
