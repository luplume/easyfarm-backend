package com.easyfarm.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.dto.UserAddReq;
import com.easyfarm.entity.Consumer;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.entity.User;
import com.easyfarm.entity.UserRole;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.IConsumerService;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IUserRoleService;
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
    
    @Autowired
    private IConsumerService consumerService;
    
    @Autowired
    private IFarmerService farmerService;
    
    @Autowired
    private IUserRoleService userRoleService;

    /** 用户登录认证 */
    @Override
    public Map<String, Object> login(User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
        wrapper.eq(User::getUsername, user.getUsername());
        wrapper.eq(User::getPassword, user.getPassword());

        User loginUser = userMapper.selectOne(wrapper);

        if (loginUser != null) {
            // 更新最后登录时间
            loginUser.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(loginUser);
            
            String key = "user:" + UUID.randomUUID();
            loginUser.setPassword(null);
            // 将用户信息存入Redis
            redisTemplate.opsForValue().set(key, loginUser, 30000, TimeUnit.MINUTES);

            Map<String, Object> data = new HashMap<>();
            data.put("token", key);
            data.put("accessToken",  key);
            return data;
        }

        return null;
    }

    /** 根据token注销用户信息 */
    @Override
    public void logout(String token) {
        redisTemplate.delete(token);
    }

    /** 根据token获取用户信息 */
    @Override
    public UserVo info(String token) {
        // 从Redis中根据token获取用户信息
        Object obj = redisTemplate.opsForValue().get(token);
        if (obj != null) {
            // 将Redis中的对象转换为User实体
            User loginUser = JSON.parseObject(JSON.toJSONString(obj), User.class);
            return getUserById(loginUser.getId());
        }

        return null;
    }

    /** 获取用户列表 */
    @Override
    public List<UserVo> getUsers(UserQueryReq userQueryReq) {
        return userMapper.selectUsers(userQueryReq);
    }
    
    /** 分页获取用户列表 */
    @Override
    public IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq) {
        // 创建分页对象
        Page<UserVo> page = new Page<>(userQueryReq.getCurrent(), userQueryReq.getSize());
        // 执行分页查询
        return userMapper.selectUsersByPage(page, userQueryReq);
    }

    /** 根据ID获取用户信息 */
    @Override
    public UserVo getUserById(Integer id) {
        return userMapper.selectUserById(id);
    }

    /** 新增用户 */
    @Override
    public boolean addUser(UserAddReq userAddReq) {
        // 创建User实体
        User user = new User();
        user.setUsername(userAddReq.getUsername());
        user.setPhone(userAddReq.getPhone());
        user.setPassword("123456"); // 默认密码
        user.setStatus(1); // 默认启用状态
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        int result = userMapper.insert(user);
        
        if (result > 0) {
            // 获取用户ID
            Integer userId = user.getId();
            // 获取手机号尾号
            String phone = userAddReq.getPhone();
            String phoneSuffix = phone.substring(phone.length() - 4);
            LocalDateTime now = LocalDateTime.now();
            
            // 默认创建消费者记录
            Consumer consumer = new Consumer();
            consumer.setUserId(userId);
            consumer.setNickname("生活家" + phoneSuffix);
            // 转换性别：男->1，女->2，其他->0
            Integer gender = "男".equals(userAddReq.getGender()) ? 1 : ("女".equals(userAddReq.getGender()) ? 2 : 0);
            consumer.setGender(gender);
            consumer.setCreatedTime(now);
            consumer.setUpdatedTime(now);
            consumerService.save(consumer);
            
            // 插入默认的消费者角色关联记录
            UserRole consumerRole = new UserRole();
            consumerRole.setUserId(userId);
            consumerRole.setRoleId(4);
            consumerRole.setCreatedTime(now);
            consumerRole.setUpdatedTime(now);
            userRoleService.save(consumerRole);
            
            // 如果选择了农户角色，则创建农户记录和角色关联记录
            if (userAddReq.getRole() != null) {
                for (String role : userAddReq.getRole()) {
                    if ("farmer".equals(role)) {
                        // 创建农户记录
                        Farmer farmer = new Farmer();
                        farmer.setUserId(userId);
                        farmer.setAuthStatus(0); // 默认未认证
                        farmer.setCreatedTime(now);
                        farmer.setUpdatedTime(now);
                        farmerService.save(farmer);
                        
                        // 插入农户角色关联记录
                        UserRole farmerRole = new UserRole();
                        farmerRole.setUserId(userId);
                        farmerRole.setRoleId(3);
                        farmerRole.setCreatedTime(now);
                        farmerRole.setUpdatedTime(now);
                        userRoleService.save(farmerRole);
                        break;
                    }
                }
            }
        }
        
        return result > 0;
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
            User dbUser = userMapper.selectById(loginUser.getId());
            if (dbUser != null) {
                // 更新用户信息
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
            wrapper.eq(User::getId, loginUser.getId());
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

    /** 删除用户 */
    @Override
    public boolean deleteUser(Integer id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            // 软删除：更新isDeleted字段为1
            user.setIsDeleted(1);
            user.setUpdatedTime(LocalDateTime.now());
            userMapper.updateById(user);
            return true;
        }
        return false;
    }
}
