package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.ShopData;
import com.easyfarm.entity.dto.ShopDataCreateReq;
import com.easyfarm.entity.dto.ShopDataQueryReq;
import com.easyfarm.entity.dto.ShopDataUpdateReq;
import com.easyfarm.entity.vo.ShopDataVo;
import com.easyfarm.mapper.ShopDataMapper;
import com.easyfarm.service.IShopDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ShopDataServiceImpl extends ServiceImpl<ShopDataMapper, ShopData> implements IShopDataService {

    @Override
    public IPage<ShopDataVo> getShopDataByPage(ShopDataQueryReq shopDataQueryReq) {
        Page<ShopDataVo> page = new Page<>(shopDataQueryReq.getCurrent(), shopDataQueryReq.getSize());
        return baseMapper.selectShopDataByPage(page, shopDataQueryReq);
    }

    @Override
    public ShopDataVo getShopDataById(Integer id) {
        ShopDataVo shopDataVo = baseMapper.selectShopDataById(id);
        if (shopDataVo == null) {
            throw new BusinessException(201, "店铺数据不存在");
        }
        return shopDataVo;
    }

    @Override
    public void createShopData(ShopDataCreateReq shopDataCreateReq) throws BusinessException {
        LambdaQueryWrapper<ShopData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopData::getShopId, shopDataCreateReq.getShopId())
                .eq(ShopData::getStatDate, shopDataCreateReq.getStatDate());
        
        ShopData existingData = baseMapper.selectOne(queryWrapper);
        if (existingData != null) {
            throw new BusinessException(201, "该店铺在该日期已存在数据记录");
        }

        ShopData shopData = new ShopData();
        BeanUtils.copyProperties(shopDataCreateReq, shopData);
        save(shopData);
    }

    @Override
    public void updateShopData(ShopDataUpdateReq shopDataUpdateReq) throws BusinessException {
        ShopData existingData = getById(shopDataUpdateReq.getId());
        if (existingData == null) {
            throw new BusinessException(201, "店铺数据不存在");
        }

        if (shopDataUpdateReq.getShopId() != null || shopDataUpdateReq.getStatDate() != null) {
            LambdaQueryWrapper<ShopData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ShopData::getShopId, shopDataUpdateReq.getShopId() != null ? shopDataUpdateReq.getShopId() : existingData.getShopId())
                    .eq(ShopData::getStatDate, shopDataUpdateReq.getStatDate() != null ? shopDataUpdateReq.getStatDate() : existingData.getStatDate())
                    .ne(ShopData::getId, shopDataUpdateReq.getId());
            
            ShopData duplicateData = baseMapper.selectOne(queryWrapper);
            if (duplicateData != null) {
                throw new BusinessException(201, "该店铺在该日期已存在数据记录");
            }
        }

        BeanUtils.copyProperties(shopDataUpdateReq, existingData, "id");
        updateById(existingData);
    }

    @Override
    public void deleteShopData(Integer id) throws BusinessException {
        ShopData shopData = getById(id);
        if (shopData == null) {
            throw new BusinessException(201, "店铺数据不存在");
        }
        removeById(id);
    }
}
