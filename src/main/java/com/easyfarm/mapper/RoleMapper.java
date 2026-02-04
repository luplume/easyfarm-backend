package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 角色表 Mapper 接口
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 根据用户ID修改角色信息
     */
    int updateRoleById(@Param("role") Role role);
}