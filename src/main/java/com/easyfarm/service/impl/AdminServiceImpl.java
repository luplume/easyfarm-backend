package com.easyfarm.service.impl;

import com.easyfarm.entity.Admin;
import com.easyfarm.mapper.AdminMapper;
import com.easyfarm.service.IAdminService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements IAdminService {

}
