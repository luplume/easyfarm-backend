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
        // 创建分页对象
        Page<Farmer> page = new Page<>(farmerQueryReq.getCurrent(), farmerQueryReq.getSize());
        // 构建查询条件
        LambdaQueryWrapper<Farmer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(farmerQueryReq.getRealName()), Farmer::getRealName, farmerQueryReq.getRealName())
                .like(StringUtils.hasText(farmerQueryReq.getIdCard()), Farmer::getIdCard, farmerQueryReq.getIdCard())
                .like(StringUtils.hasText(farmerQueryReq.getFarmName()), Farmer::getFarmName, farmerQueryReq.getFarmName())
                .like(StringUtils.hasText(farmerQueryReq.getFarmAddress()), Farmer::getFarmAddress, farmerQueryReq.getFarmAddress())
                .eq(farmerQueryReq.getAuthStatus() != null, Farmer::getAuthStatus, farmerQueryReq.getAuthStatus());

        // 执行分页查询
        return baseMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public boolean submitAuth(Farmer farmer) throws BusinessException {
        // 检查是否已存在该用户的农户信息
        Farmer existingFarmer = baseMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, farmer.getUserId())
        );

        if (existingFarmer != null) {
            // 更新现有农户信息
            existingFarmer.setRealName(farmer.getRealName());
            existingFarmer.setIdCard(farmer.getIdCard());
            existingFarmer.setFarmName(farmer.getFarmName());
            existingFarmer.setFarmAddress(farmer.getFarmAddress());
            existingFarmer.setAuthFileUrl(farmer.getAuthFileUrl());
            existingFarmer.setAuthStatus(Constants.FARMER_AUTH_STATUS_AUDITING); // 设置为审核中状态
            existingFarmer.setUpdatedTime(LocalDateTime.now());
            return baseMapper.updateById(existingFarmer) > 0;
        } else {
            // 新增农户信息
            farmer.setAuthStatus(Constants.FARMER_AUTH_STATUS_AUDITING); // 设置为审核中状态
            farmer.setCreatedTime(LocalDateTime.now());
            farmer.setUpdatedTime(LocalDateTime.now());
            return save(farmer);
        }
    }

    @Override
    public boolean auditAuth(Integer id, Integer authStatus) throws BusinessException {
        // 验证认证状态值是否有效
        boolean isValidStatus = authStatus.equals(Constants.FARMER_AUTH_STATUS_PENDING) ||
                authStatus.equals(Constants.FARMER_AUTH_STATUS_AUDITING) ||
                authStatus.equals(Constants.FARMER_AUTH_STATUS_APPROVED) ||
                authStatus.equals(Constants.FARMER_AUTH_STATUS_FAILED);
        if (!isValidStatus) {
            throw new BusinessException(201, "无效的认证状态值");
        }

        // 查询农户信息
        Farmer farmer = getById(id);
        if (farmer == null) {
            throw new BusinessException(201, "农户不存在");
        }

        // 更新认证状态
        farmer.setAuthStatus(authStatus);
        farmer.setAuthTime(LocalDateTime.now());
        farmer.setUpdatedTime(LocalDateTime.now());

        return updateById(farmer);
    }
}
