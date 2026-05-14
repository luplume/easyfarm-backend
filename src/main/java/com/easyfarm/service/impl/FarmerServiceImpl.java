package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.Shop;
import com.easyfarm.entity.User;
import com.easyfarm.entity.UserRole;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.FarmerVo;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.mapper.UserRoleMapper;
import com.easyfarm.service.IFarmerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.service.IShopService;
import com.easyfarm.security.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class FarmerServiceImpl extends ServiceImpl<FarmerMapper, Farmer> implements IFarmerService {

    @Autowired
    UserRoleMapper userRoleMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    IFileStorageService fileStorageService;

    @Autowired
    IShopService shopService;

    @Override
    public IPage<FarmerVo> getFarmersByPage(FarmerQueryReq farmerQueryReq) {
        Page<FarmerVo> page = new Page<>(farmerQueryReq.getCurrent(), farmerQueryReq.getSize());
        return baseMapper.selectFarmerPage(page, farmerQueryReq);
    }

    @Override
    public FarmerVo getFarmerById(Integer id) {
        Farmer farmer = getById(id);
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }
        return convertToVo(farmer);
    }

    @Override
    public void createFarmer(FarmerCreateReq farmerCreateReq) throws BusinessException {
        Farmer existingFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, farmerCreateReq.getUserId())
        );
        if (existingFarmer != null) {
            throw new BusinessException(201, "该用户已存在农户信息");
        }

        Farmer farmer = new Farmer();
        BeanUtils.copyProperties(farmerCreateReq, farmer);
        farmer.setStatus(Constants.FARMER_STATUS_PENDING);
        farmer.setCreatedTime(LocalDateTime.now());
        farmer.setUpdatedTime(LocalDateTime.now());
        save(farmer);
    }

    @Override
    public void updateFarmer(FarmerUpdateReq farmerUpdateReq) throws BusinessException {
        Farmer existingFarmer = getById(farmerUpdateReq.getId());
        if (existingFarmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        if (StringUtils.hasText(farmerUpdateReq.getCertificationImage()) 
                && !farmerUpdateReq.getCertificationImage().equals(existingFarmer.getCertificationImage())) {
            if (StringUtils.hasText(existingFarmer.getCertificationImage())) {
                fileStorageService.deleteFile(existingFarmer.getCertificationImage());
            }
        }

        BeanUtils.copyProperties(farmerUpdateReq, existingFarmer, "id", "userId", "status", "createdTime");
        existingFarmer.setUpdatedTime(LocalDateTime.now());
        updateById(existingFarmer);
    }

    @Override
    public void deleteFarmer(Integer id) throws BusinessException {
        Farmer farmer = getById(id);
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        if (StringUtils.hasText(farmer.getCertificationImage())) {
            fileStorageService.deleteFile(farmer.getCertificationImage());
        }

        removeById(id);
    }

    @Override
    public void auth(FarmerAuthReq farmerAuthReq) {
        Integer userId = UserContext.getUserId();

        Farmer idCardFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getIdCard, farmerAuthReq.getIdCard())
        );
        if (idCardFarmer != null && !idCardFarmer.getUserId().equals(userId)) {
            throw new BusinessException(201, "该身份证号已被其他用户使用");
        }

        if (StringUtils.hasText(farmerAuthReq.getPhone())) {
            User user = userMapper.selectById(userId);
            if (user != null && !farmerAuthReq.getPhone().equals(user.getPhone())) {
                user.setPhone(farmerAuthReq.getPhone());
                user.setUpdatedTime(LocalDateTime.now());
                userMapper.updateById(user);
            }
        }

        Farmer existingFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (existingFarmer == null) {
            Farmer farmer = new Farmer();
            BeanUtils.copyProperties(farmerAuthReq, farmer);
            farmer.setUserId(userId);
            farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
            farmer.setCreatedTime(LocalDateTime.now());
            farmer.setUpdatedTime(LocalDateTime.now());
            save(farmer);
            
            createShop(farmer.getId(), farmerAuthReq);
            return;
        }

        switch (existingFarmer.getStatus()) {
            case 2:
                throw new BusinessException(201, "您已完成认证，无需重复提交");
            case 4:
                throw new BusinessException(201, "您的认证已被禁用，请联系管理员");
            case 1:
            case 0:
            case 3:
                deleteOldImages(existingFarmer, farmerAuthReq);
                
                BeanUtils.copyProperties(farmerAuthReq, existingFarmer, "id", "userId", "status", "createdTime");
                existingFarmer.setStatus(Constants.FARMER_STATUS_AUDITING);
                existingFarmer.setUpdatedTime(LocalDateTime.now());
                updateById(existingFarmer);
                
                updateShop(existingFarmer.getId(), farmerAuthReq);
                break;
            default:
                Farmer farmer = new Farmer();
                BeanUtils.copyProperties(farmerAuthReq, farmer);
                farmer.setUserId(userId);
                farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
                farmer.setCreatedTime(LocalDateTime.now());
                farmer.setUpdatedTime(LocalDateTime.now());
                save(farmer);
                
                createShop(farmer.getId(), farmerAuthReq);
        }
    }
    
    private void deleteOldImages(Farmer existingFarmer, FarmerAuthReq farmerAuthReq) {
        if (StringUtils.hasText(existingFarmer.getIdCardFront()) 
                && !existingFarmer.getIdCardFront().equals(farmerAuthReq.getIdCardFront())) {
            fileStorageService.deleteFile(existingFarmer.getIdCardFront());
        }
        if (StringUtils.hasText(existingFarmer.getIdCardBack()) 
                && !existingFarmer.getIdCardBack().equals(farmerAuthReq.getIdCardBack())) {
            fileStorageService.deleteFile(existingFarmer.getIdCardBack());
        }
        if (StringUtils.hasText(existingFarmer.getCertificationImage()) 
                && !existingFarmer.getCertificationImage().equals(farmerAuthReq.getCertificationImage())) {
            fileStorageService.deleteFile(existingFarmer.getCertificationImage());
        }
    }
    
    private void createShop(Integer farmerId, FarmerAuthReq farmerAuthReq) {
        Shop shop = new Shop();
        shop.setFarmerId(farmerId);
        shop.setShopName(farmerAuthReq.getShopName());
        shop.setDescription(farmerAuthReq.getShopIntro());
        shop.setProvince(farmerAuthReq.getProvince());
        shop.setCity(farmerAuthReq.getCity());
        shop.setDistrict(farmerAuthReq.getDistrict());
        shop.setDetailAddress(farmerAuthReq.getDetailAddress());
        shop.setStatus(0);
        shop.setCreatedTime(LocalDateTime.now());
        shop.setUpdatedTime(LocalDateTime.now());
        shopService.save(shop);
    }
    
    private void updateShop(Integer farmerId, FarmerAuthReq farmerAuthReq) {
        Shop existingShop = shopService.getOne(
                new LambdaQueryWrapper<Shop>()
                        .eq(Shop::getFarmerId, farmerId)
        );
        
        if (existingShop != null) {
            existingShop.setShopName(farmerAuthReq.getShopName());
            existingShop.setDescription(farmerAuthReq.getShopIntro());
            existingShop.setProvince(farmerAuthReq.getProvince());
            existingShop.setCity(farmerAuthReq.getCity());
            existingShop.setDistrict(farmerAuthReq.getDistrict());
            existingShop.setDetailAddress(farmerAuthReq.getDetailAddress());
            existingShop.setUpdatedTime(LocalDateTime.now());
            shopService.updateById(existingShop);
        } else {
            createShop(farmerId, farmerAuthReq);
        }
    }

    @Override
    public void audit(FarmerAuditReq farmerAuditReq) throws BusinessException {
        Farmer farmer = getById(farmerAuditReq.getId());
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        if (!Constants.FARMER_STATUS_AUDITING.equals(farmer.getStatus())) {
            throw new BusinessException(201, "该农户不在待审核状态，无法审核");
        }

        Integer auditStatus = farmerAuditReq.getStatus();
        if (!Constants.FARMER_STATUS_APPROVED.equals(auditStatus) 
                && !Constants.FARMER_STATUS_FAILED.equals(auditStatus)) {
            throw new BusinessException(201, "审核状态无效，只能选择通过或拒绝");
        }

        farmer.setStatus(auditStatus);
        farmer.setRemark(farmerAuditReq.getRemark());
        farmer.setAuthTime(LocalDateTime.now());
        farmer.setUpdatedTime(LocalDateTime.now());

        updateById(farmer);

        if (Constants.FARMER_STATUS_APPROVED.equals(auditStatus)) {
            UserRole existingUserRole = userRoleMapper.selectOne(
                    new LambdaQueryWrapper<UserRole>()
                            .eq(UserRole::getUserId, farmer.getUserId())
                            .eq(UserRole::getRoleId, Constants.ROLE_FARMER_ID)
            );

            if (existingUserRole == null) {
                UserRole userRole = new UserRole();
                userRole.setUserId(farmer.getUserId());
                userRole.setRoleId(Constants.ROLE_FARMER_ID);
                userRole.setCreatedTime(LocalDateTime.now());
                userRole.setUpdatedTime(LocalDateTime.now());
                userRoleMapper.insert(userRole);
            }

            Shop shop = shopService.getOne(
                    new LambdaQueryWrapper<Shop>()
                            .eq(Shop::getFarmerId, farmer.getId())
            );
            if (shop != null) {
                shop.setStatus(1);
                shop.setOpenTime(LocalDateTime.now());
                shop.setUpdatedTime(LocalDateTime.now());
                shopService.updateById(shop);
            }
        }
    }

    @Override
    public FarmerVo getCurrentFarmer() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            return null;
        }

        Farmer farmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (farmer == null) {
            return null;
        }

        return convertToVo(farmer);
    }

    @Override
    public void toggleStatus(FarmerToggleStatusReq farmerToggleStatusReq) throws BusinessException {
        Farmer farmer = getById(farmerToggleStatusReq.getId());
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        Integer currentStatus = farmer.getStatus();
        Integer newStatus = farmerToggleStatusReq.getStatus();

        if (!Constants.FARMER_STATUS_APPROVED.equals(currentStatus) 
                && !Constants.FARMER_STATUS_DISABLED.equals(currentStatus)) {
            throw new BusinessException(201, "该农户当前状态不支持禁用/解禁操作");
        }

        if (!Constants.FARMER_STATUS_APPROVED.equals(newStatus) 
                && !Constants.FARMER_STATUS_DISABLED.equals(newStatus)) {
            throw new BusinessException(201, "目标状态无效，只能设置为已认证或禁用");
        }

        if (currentStatus.equals(newStatus)) {
            String action = Constants.FARMER_STATUS_DISABLED.equals(newStatus) ? "已禁用" : "已解禁";
            throw new BusinessException(201, "该农户" + action + "，无需重复操作");
        }

        farmer.setStatus(newStatus);
        farmer.setUpdatedTime(LocalDateTime.now());

        updateById(farmer);
    }

    private FarmerVo convertToVo(Farmer farmer) {
        FarmerVo vo = new FarmerVo();
        BeanUtils.copyProperties(farmer, vo);
        
        if (farmer.getUserId() != null) {
            User user = userMapper.selectById(farmer.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
            }
        }
        
        return vo;
    }
}
