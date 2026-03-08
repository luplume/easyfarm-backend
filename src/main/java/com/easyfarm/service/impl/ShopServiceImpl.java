package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.Shop;
import com.easyfarm.entity.dto.ShopQueryReq;
import com.easyfarm.entity.vo.ShopVO;
import com.easyfarm.mapper.ShopMapper;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 店铺服务实现类
 */
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Autowired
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
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        LambdaQueryWrapper<Farmer> farmerQuery = new LambdaQueryWrapper<>();
        farmerQuery.eq(Farmer::getUserId, userId);
        Farmer farmer = farmerService.getOne(farmerQuery);
        if (farmer == null) {
            throw new BusinessException(201, "您还不是农户，请先申请农户认证");
        }

        ShopVO shop = baseMapper.selectShopVOByFarmerId(farmer.getId());
        if (shop == null) {
            throw new BusinessException(201, "您还没有店铺，请先创建店铺");
        }

        return shop;
    }

    @Override
    public boolean updateShop(Shop shop) {
        Shop existingShop = getById(shop.getId());
        if (existingShop == null) {
            return false;
        }
        
        if (StringUtils.hasText(existingShop.getAvatar()) 
                && !existingShop.getAvatar().equals(shop.getAvatar())) {
            fileStorageService.deleteFile(existingShop.getAvatar());
        }
        
        shop.setUpdatedTime(LocalDateTime.now());
        return updateById(shop);
    }
}
