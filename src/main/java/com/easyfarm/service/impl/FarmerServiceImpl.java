package com.easyfarm.service.impl;

import com.easyfarm.entity.Farmer;
import com.easyfarm.mapper.FarmerMapper;
import com.easyfarm.service.IFarmerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 农户服务实现类
 */
@Service
public class FarmerServiceImpl extends ServiceImpl<FarmerMapper, Farmer> implements IFarmerService {

}
