package com.easyfarm.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.vo.UserVO;
import com.easyfarm.entity.User;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
            data.put("accessToken",  key);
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
            UserVO userVO = getUserById(loginUser.getUserId());

            Map<String, Object> data = new HashMap<>();
            data.put("id", userVO.getUserId());
            data.put("username", userVO.getUsername());
            data.put("email", userVO.getEmail());
            data.put("phone", userVO.getPhone());
            data.put("avatar", userVO.getAvatar());
            data.put("gender", userVO.getGender());
            data.put("nickname", userVO.getNickname());
            data.put("realName", userVO.getRealName());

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

    /** 修改用户信息 */
    @Override
    public boolean updateUser(String token, User user) {
        // 从Redis中根据token获取用户信息
        Object obj = redisTemplate.opsForValue().get(token);
        if (obj != null) {
            // 将Redis中的对象转换为User实体
            User loginUser = JSON.parseObject(JSON.toJSONString(obj), User.class);

            // 根据用户ID查询数据库中的用户信息
            User dbUser = userMapper.selectById(loginUser.getUserId());
            if (dbUser != null) {
                // 更新用户信息（只更新允许修改的字段）
                dbUser.setPhone(user.getPhone());
                dbUser.setEmail(user.getEmail());
                dbUser.setAvatar(user.getAvatar());
                dbUser.setUpdatedTime(LocalDateTime.now());

                // 更新数据库
                userMapper.updateById(dbUser);

                // 更新Redis中的用户信息
                dbUser.setPassword(null);
                redisTemplate.opsForValue().set(token, dbUser, 30, TimeUnit.MINUTES);

                return true;
            }
        }
        return false;
    }

    /** 修改密码 */
    @Override
    public boolean updatePassword(String token, String oldPassword, String newPassword) {
        // 从Redis中根据token获取用户信息
        Object obj = redisTemplate.opsForValue().get(token);
        if (obj != null) {
            // 将Redis中的对象转换为User实体
            User loginUser = JSON.parseObject(JSON.toJSONString(obj), User.class);
            
            // 验证旧密码是否正确
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
            wrapper.eq(User::getUserId, loginUser.getUserId());
            wrapper.eq(User::getPassword, oldPassword);
            
            User user = userMapper.selectOne(wrapper);
            if (user != null) {
                // 更新密码
                user.setPassword(newPassword);
                user.setUpdatedTime(LocalDateTime.now());
                userMapper.updateById(user);
                
                // 更新Redis中的用户信息
                user.setPassword(null);
                redisTemplate.opsForValue().set(token, user, 30, TimeUnit.MINUTES);
                
                return true;
            }
        }
        return false;
    }

    /** 获取所有用户列表 */
    @Override
    public List<UserVO> getUserList(String username, String gender, String phone, String email, String status) {
        return userMapper.selectAllUsers(username, gender, phone, email, status);
    }

    /** 根据用户ID获取用户信息 */
    @Override
    public UserVO getUserById(Integer userId) {
        return userMapper.selectUserById(userId);
    }
}
