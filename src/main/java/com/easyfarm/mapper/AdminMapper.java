package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Admin;
import com.easyfarm.entity.dto.AdminQueryReq;
import com.easyfarm.entity.vo.AdminVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

    IPage<AdminVo> selectAdminPage(Page<AdminVo> page, @Param("req") AdminQueryReq req);
}
