package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.Farmer;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.service.IFarmerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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

    @Override
    public IPage<Farmer> getFarmersByPage(FarmerQueryReq farmerQueryReq) {
        Page<Farmer> page = new Page<>(farmerQueryReq.getCurrent(), farmerQueryReq.getSize());
        LambdaQueryWrapper<Farmer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(farmerQueryReq.getRealName()), Farmer::getRealName, farmerQueryReq.getRealName())
                .like(StringUtils.hasText(farmerQueryReq.getIdCard()), Farmer::getIdCard, farmerQueryReq.getIdCard())
                .like(StringUtils.hasText(farmerQueryReq.getProvince()), Farmer::getProvince, farmerQueryReq.getProvince())
                .like(StringUtils.hasText(farmerQueryReq.getCity()), Farmer::getCity, farmerQueryReq.getCity())
                .like(StringUtils.hasText(farmerQueryReq.getDistrict()), Farmer::getDistrict, farmerQueryReq.getDistrict())
                .eq(farmerQueryReq.getStatus() != null, Farmer::getStatus, farmerQueryReq.getStatus());

        return baseMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public boolean submitAuth(Farmer farmer) throws BusinessException {
        Farmer existingFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, farmer.getUserId())
        );

        if (existingFarmer != null) {
            existingFarmer.setRealName(farmer.getRealName());
            existingFarmer.setIdCard(farmer.getIdCard());
            existingFarmer.setProvince(farmer.getProvince());
            existingFarmer.setCity(farmer.getCity());
            existingFarmer.setDistrict(farmer.getDistrict());
            existingFarmer.setDetailAddress(farmer.getDetailAddress());
            existingFarmer.setCertificationImage(farmer.getCertificationImage());
            existingFarmer.setStatus(Constants.FARMER_STATUS_AUDITING);
            existingFarmer.setUpdatedTime(LocalDateTime.now());
            return baseMapper.updateById(existingFarmer) > 0;
        } else {
            farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
            farmer.setCreatedTime(LocalDateTime.now());
            farmer.setUpdatedTime(LocalDateTime.now());
            return save(farmer);
        }
    }

    @Override
    public boolean auditAuth(Integer id, Integer status) throws BusinessException {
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
        farmer.setAuthTime(LocalDateTime.now());
        farmer.setUpdatedTime(LocalDateTime.now());

        return updateById(farmer);
    }
}
