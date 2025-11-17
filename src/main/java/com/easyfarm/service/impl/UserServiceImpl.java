package com.easyfarm.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.User;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 用户基础表 服务实现类
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Resource
    RedisTemplate redisTemplate;

    @Autowired
    private UserMapper userMapper;

    /** 用户登录认证 */
    @Override
    public Map<String, Object> login(User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
        wrapper.eq(User::getUsername, user.getUsername());
        wrapper.eq(User::getPassword, user.getPassword());

        User loginUser = userMapper.selectOne(wrapper);

        if (loginUser != null) {
            String key = "user:" + UUID.randomUUID();
            loginUser.setPassword(null);
            // 将用户信息存入Redis
            redisTemplate.opsForValue().set(key, loginUser, 30, TimeUnit.MINUTES);

            Map<String, Object> data = new HashMap<>();
            data.put("token", key);
            return data;
        }

        return null;
    }

    /** 根据token获取用户信息 */
    @Override
    public Map<String, Object> info(String token) {
        // 从Redis中根据token获取用户信息
        Object obj = redisTemplate.opsForValue().get(token);
        if (obj != null) {
            // 将Redis中的对象转换为User实体
            User loginUser = JSON.parseObject(JSON.toJSONString(obj), User.class);

            Map<String, Object> data = new HashMap<>();
            data.put("id", loginUser.getUserId());
            data.put("username", loginUser.getUsername());

            List<String> roles = new ArrayList<>();
            data.put("roles", roles);
            return data;
        }

        return null;
    }

    /** 根据token注销用户信息 */
    @Override
    public void logout(String token) {
        redisTemplate.delete(token);
    }
}
