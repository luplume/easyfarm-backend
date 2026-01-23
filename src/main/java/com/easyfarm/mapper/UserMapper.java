package com.easyfarm.mapper;

import com.easyfarm.entity.vo.UserVO;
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
    List<UserVO> selectAllUsers(
            @Param("username") String username,
            @Param("gender") String gender,
            @Param("phone") String phone,
            @Param("email") String email,
            @Param("status") String status);

    /**
     * 根据用户ID查询用户信息
     */
    UserVO selectUserById(Integer userId);
}
