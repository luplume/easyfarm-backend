package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.UserRole;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.mapper.UserRoleMapper;
import com.easyfarm.service.IFarmerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.utils.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.dto.FarmerQueryReq;

import java.time.LocalDateTime;

/**
 * 农户服务实现类
 */
@Service
public class FarmerServiceImpl extends ServiceImpl<FarmerMapper, Farmer> implements IFarmerService {

    private final UserRoleMapper userRoleMapper;
    private final IFileStorageService fileStorageService;

    public FarmerServiceImpl(UserRoleMapper userRoleMapper, IFileStorageService fileStorageService) {
        this.userRoleMapper = userRoleMapper;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public IPage<Farmer> getFarmersByPage(FarmerQueryReq farmerQueryReq) {
        Page<Farmer> page = new Page<>(farmerQueryReq.getCurrent(), farmerQueryReq.getSize());
        LambdaQueryWrapper<Farmer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(farmerQueryReq.getRealName()), Farmer::getRealName, farmerQueryReq.getRealName())
                .like(StringUtils.hasText(farmerQueryReq.getIdCard()), Farmer::getIdCard, farmerQueryReq.getIdCard())
                .and(StringUtils.hasText(farmerQueryReq.getAddress()), wrapper -> wrapper
                        .like(Farmer::getProvince, farmerQueryReq.getAddress())
                        .or()
                        .like(Farmer::getCity, farmerQueryReq.getAddress())
                        .or()
                        .like(Farmer::getDistrict, farmerQueryReq.getAddress())
                        .or()
                        .like(Farmer::getDetailAddress, farmerQueryReq.getAddress()))
                .in(farmerQueryReq.getStatusList() != null && !farmerQueryReq.getStatusList().isEmpty(), Farmer::getStatus, farmerQueryReq.getStatusList())
                .eq(farmerQueryReq.getStatus() != null, Farmer::getStatus, farmerQueryReq.getStatus())
                .orderByDesc(Farmer::getCreatedTime);

        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public boolean auth(Farmer farmer) throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }
        farmer.setUserId(userId);
        
        Farmer existingFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );

        if (existingFarmer == null) {
            farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
            farmer.setCreatedTime(LocalDateTime.now());
            farmer.setUpdatedTime(LocalDateTime.now());
            return save(farmer);
        }

        switch (existingFarmer.getStatus()) {
            case 1:
                throw new BusinessException(201, "认证申请待审核，请勿重复提交");
            case 2:
                throw new BusinessException(201, "您已完成认证，无需重复提交");
            case 4:
                throw new BusinessException(201, "您的认证已被禁用，请联系管理员");
            case 0:
            case 3:
                if (StringUtils.hasText(existingFarmer.getCertificationImage()) 
                        && !existingFarmer.getCertificationImage().equals(farmer.getCertificationImage())) {
                    fileStorageService.deleteFile(existingFarmer.getCertificationImage());
                }
                farmer.setId(existingFarmer.getId());
                farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
                farmer.setCreatedTime(existingFarmer.getCreatedTime());
                farmer.setUpdatedTime(LocalDateTime.now());
                return updateById(farmer);
            default:
                farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
                farmer.setCreatedTime(LocalDateTime.now());
                farmer.setUpdatedTime(LocalDateTime.now());
                return save(farmer);
        }
    }

    @Override
    public boolean audit(Integer id, Integer status, String remark) throws BusinessException {
        boolean isValidStatus = status.equals(Constants.FARMER_STATUS_PENDING) ||
                status.equals(Constants.FARMER_STATUS_AUDITING) ||
                status.equals(Constants.FARMER_STATUS_APPROVED) ||
                status.equals(Constants.FARMER_STATUS_FAILED) ||
                status.equals(Constants.FARMER_STATUS_DISABLED);
        if (!isValidStatus) {
            throw new BusinessException(201, "无效的状态值");
        }

        Farmer farmer = getById(id);
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        farmer.setStatus(status);
        farmer.setRemark(remark);
        farmer.setAuthTime(LocalDateTime.now());
        farmer.setUpdatedTime(LocalDateTime.now());

        boolean updated = updateById(farmer);

        if (updated && status.equals(Constants.FARMER_STATUS_APPROVED)) {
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
        }

        return updated;
    }

    @Override
    public boolean updateFarmer(Farmer farmer) {
        Farmer existingFarmer = getById(farmer.getId());
        if (existingFarmer == null) {
            return false;
        }
        
        if (StringUtils.hasText(existingFarmer.getCertificationImage()) 
                && !existingFarmer.getCertificationImage().equals(farmer.getCertificationImage())) {
            fileStorageService.deleteFile(existingFarmer.getCertificationImage());
        }
        
        farmer.setUpdatedTime(LocalDateTime.now());
        return updateById(farmer);
    }
}
