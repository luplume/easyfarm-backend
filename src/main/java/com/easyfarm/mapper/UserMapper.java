package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户基础表 Mapper 接口
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 查询所有用户信息
     */
    List<UserVo> selectUsers(@Param("userQueryReq") UserQueryReq userQueryReq);
    
    /**
     * 分页查询所有用户信息
     */
    IPage<UserVo> selectUsersByPage(IPage<UserVo> page, @Param("userQueryReq") UserQueryReq userQueryReq);

    /**
     * 根据用户ID查询用户信息
     */
    UserVo selectUserById(Integer id);

    /**
     * 根据用户ID查询当前用户信息
     */
    CurrentUserVo selectCurrentUserById(Integer id);
    
    /**
     * 根据用户ID修改用户信息
     */
    int updateUser(@Param("user") User user);
}
