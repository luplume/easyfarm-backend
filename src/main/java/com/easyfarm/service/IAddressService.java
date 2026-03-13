package com.easyfarm.service;

import com.easyfarm.entity.Address;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.AddressVo;

public interface IAddressService extends IService<Address> {

    /**
     * 分页查询收货地址列表
     * @param addressQueryReq 查询参数
     * @return 收货地址列表
     */
    IPage<AddressVo> getAddressesByPage(AddressQueryReq addressQueryReq);

    /**
     * 根据id查询收货地址信息
     * @param id 收货地址id
     * @return 收货地址信息
     */
    AddressVo getAddressById(Integer id);

    /**
     * 创建收货地址
     * @param addressCreateReq 创建参数
     */
    void createAddress(AddressCreateReq addressCreateReq) throws BusinessException;

    /**
     * 更新收货地址信息
     * @param addressUpdateReq 更新参数
     */
    void updateAddress(AddressUpdateReq addressUpdateReq) throws BusinessException;

    /**
     * 删除收货地址
     * @param id 收货地址id
     */
    void deleteAddress(Integer id) throws BusinessException;

    /**
     * 设置默认地址
     * @param id 收货地址id
     * @param consumerId 消费者id
     */
    void setDefaultAddress(Integer id, Integer consumerId) throws BusinessException;
}