package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Admin;
import com.easyfarm.entity.User;
import com.easyfarm.entity.dto.AdminCreateReq;
import com.easyfarm.entity.dto.AdminQueryReq;
import com.easyfarm.entity.dto.AdminUpdateReq;
import com.easyfarm.entity.vo.AdminVo;
import com.easyfarm.mapper.AdminMapper;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.IAdminService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements IAdminService {

    @Autowired
    UserMapper userMapper;

    @Override
    public IPage<AdminVo> getAdminsByPage(AdminQueryReq adminQueryReq) {
        Page<AdminVo> page = new Page<>(adminQueryReq.getCurrent(), adminQueryReq.getSize());
        return baseMapper.selectAdminPage(page, adminQueryReq);
    }

    @Override
    public AdminVo getAdminById(Integer id) {
        Admin admin = getById(id);
        if (admin == null) {
            throw new BusinessException(201, "管理员不存在");
        }
        return convertToVo(admin);
    }

    @Override
    public void createAdmin(AdminCreateReq adminCreateReq) throws BusinessException {
        Admin existingAdmin = baseMapper.selectOne(
                new LambdaQueryWrapper<Admin>()
                        .eq(Admin::getUserId, adminCreateReq.getUserId())
        );
        if (existingAdmin != null) {
            throw new BusinessException(201, "该用户已存在管理员信息");
        }

        Admin admin = new Admin();
        BeanUtils.copyProperties(adminCreateReq, admin);
        admin.setStatus(1);
        admin.setCreatedTime(LocalDateTime.now());
        admin.setUpdatedTime(LocalDateTime.now());
        save(admin);
    }

    @Override
    public void updateAdmin(AdminUpdateReq adminUpdateReq) throws BusinessException {
        Admin existingAdmin = getById(adminUpdateReq.getId());
        if (existingAdmin == null) {
            throw new BusinessException(201, "管理员不存在");
        }

        BeanUtils.copyProperties(adminUpdateReq, existingAdmin, "id", "userId", "createdTime");
        existingAdmin.setUpdatedTime(LocalDateTime.now());
        updateById(existingAdmin);
    }

    @Override
    public void deleteAdmin(Integer id) throws BusinessException {
        Admin admin = getById(id);
        if (admin == null) {
            throw new BusinessException(201, "管理员不存在");
        }

        removeById(id);
    }

    private AdminVo convertToVo(Admin admin) {
        AdminVo vo = new AdminVo();
        BeanUtils.copyProperties(admin, vo);
        
        if (admin.getUserId() != null) {
            User user = userMapper.selectById(admin.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
            }
        }
        
        return vo;
    }
}
