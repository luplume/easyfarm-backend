package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Address;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.AddressVo;
import com.easyfarm.mapper.AddressMapper;
import com.easyfarm.service.IAddressService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {

    @Override
    public IPage<AddressVo> getAddressesByPage(AddressQueryReq addressQueryReq) {
        Page<AddressVo> page = new Page<>(addressQueryReq.getCurrent(), addressQueryReq.getSize());
        return baseMapper.selectAddressPage(page, addressQueryReq);
    }

    @Override
    public AddressVo getAddressById(Integer id) {
        Address address = getById(id);
        if (address == null) {
            throw new BusinessException(201, "收货地址不存在");
        }
        return convertToVo(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAddress(AddressCreateReq addressCreateReq) throws BusinessException {
        Address address = new Address();
        BeanUtils.copyProperties(addressCreateReq, address);
        
        if (addressCreateReq.getIsDefault() != null && addressCreateReq.getIsDefault() == 1) {
            clearDefaultAddress(addressCreateReq.getConsumerId());
        }
        
        address.setCreatedTime(LocalDateTime.now());
        address.setUpdatedTime(LocalDateTime.now());
        save(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(AddressUpdateReq addressUpdateReq) throws BusinessException {
        Address existingAddress = getById(addressUpdateReq.getId());
        if (existingAddress == null) {
            throw new BusinessException(201, "收货地址不存在");
        }

        if (addressUpdateReq.getIsDefault() != null && addressUpdateReq.getIsDefault() == 1) {
            clearDefaultAddress(existingAddress.getConsumerId());
        }

        BeanUtils.copyProperties(addressUpdateReq, existingAddress, "id", "consumerId", "createdTime");
        existingAddress.setUpdatedTime(LocalDateTime.now());
        updateById(existingAddress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Integer id) throws BusinessException {
        Address address = getById(id);
        if (address == null) {
            throw new BusinessException(201, "收货地址不存在");
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Integer id, Integer consumerId) throws BusinessException {
        Address address = getById(id);
        if (address == null) {
            throw new BusinessException(201, "收货地址不存在");
        }
        
        if (!address.getConsumerId().equals(consumerId)) {
            throw new BusinessException(201, "无权操作此地址");
        }

        clearDefaultAddress(consumerId);
        
        address.setIsDefault(1);
        address.setUpdatedTime(LocalDateTime.now());
        updateById(address);
    }

    /**
     * 清空用户的默认收货地址
     * @param consumerId 用户id
     */
    private void clearDefaultAddress(Integer consumerId) {
        LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Address::getConsumerId, consumerId)
                .eq(Address::getIsDefault, 1)
                .set(Address::getIsDefault, 0)
                .set(Address::getUpdatedTime, LocalDateTime.now());
        update(updateWrapper);
    }

    private AddressVo convertToVo(Address address) {
        AddressVo vo = new AddressVo();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }
}