package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.service.IAuthService;
import com.easyfarm.utils.JwtUtils;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.User;
import com.easyfarm.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Service
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private IUserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 登录失败次数限制
     */
    @Value("${spring.security.login.max-attempts}")
    private int maxLoginAttempts;

    /**
     * 登录失败锁定时间（分钟）
     */
    @Value("${spring.security.login.lock-time-minutes}")
    private int lockTimeMinutes;

    /**
     * Redis键前缀
     */
    private static final String LOGIN_ATTEMPTS_PREFIX = "login:attempts:";
    private static final String USER_LOCKED_PREFIX = "user:locked:";
    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 验证参数
        if (!StringUtils.hasText(loginRequest.getUsername()) || !StringUtils.hasText(loginRequest.getPassword())) {
            throw new BusinessException(201, "用户名和密码不能为空");
        }

        String username = loginRequest.getUsername();

        // 检查用户是否被锁定
        if (isUserLocked(username)) {
            throw new BusinessException(201, "登录失败次数过多，请" + lockTimeMinutes + "分钟后再试");
        }

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userService.getOne(queryWrapper);

        // 验证用户是否存在
        if (user == null) {
            recordLoginAttempt(username);
            throw new BusinessException(201, "用户不存在");
        }

        // 验证用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(201, "账号已禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            recordLoginAttempt(username);
            throw new BusinessException(201, "密码错误");
        }

        // 登录成功，重置登录失败次数
        resetLoginAttempts(username);

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);

        // 生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String accessToken = jwtUtils.generateToken(user.getUsername(), claims);
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername(), claims);

        // 构建响应
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(refreshToken);
        loginResponse.setTokenType("Bearer");
        loginResponse.setUser(user);

        return loginResponse;
    }

    @Override
    public boolean register(RegisterRequest registerRequest) {
        // 验证参数
        if (!StringUtils.hasText(registerRequest.getUsername()) || !StringUtils.hasText(registerRequest.getPassword())) {
            throw new BusinessException(201, "用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerRequest.getUsername());
        if (userService.count(queryWrapper) > 0) {
            throw new BusinessException(201, "用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setPhone(registerRequest.getPhone());
        user.setEmail(registerRequest.getEmail());
        user.setStatus(1); // 默认启用
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        user.setIsDeleted(0);

        // 保存用户
        boolean saved = userService.save(user);
        if (!saved) {
            throw new BusinessException(201, "注册失败，请稍后重试");
        }

        return true;
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证refreshToken是否有效
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(201, "刷新令牌无效");
        }

        // 检查refreshToken是否在黑名单中
        if (isTokenInBlacklist(refreshToken)) {
            throw new BusinessException(201, "刷新令牌已被注销");
        }

        // 检查是否为刷新令牌
        String tokenType = (String) jwtUtils.getClaimFromToken(refreshToken, "type");
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException(201, "请使用刷新令牌");
        }

        // 从refreshToken中获取用户名
        String username = jwtUtils.getSubjectFromToken(refreshToken);

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userService.getOne(queryWrapper);

        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

        // 将旧的refreshToken加入黑名单
        try {
            long expiration = jwtUtils.parseToken(refreshToken).getExpiration().getTime() - System.currentTimeMillis();
            if (expiration > 0) {
                redisTemplate.opsForValue().set(
                        TOKEN_BLACKLIST_PREFIX + refreshToken,
                        "",
                        expiration,
                        TimeUnit.MILLISECONDS
                );
            }
        } catch (Exception e) {
            // 忽略解析错误
        }

        // 生成新token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String accessToken = jwtUtils.generateToken(user.getUsername(), claims);
        String newRefreshToken = jwtUtils.generateRefreshToken(user.getUsername(), claims);

        // 构建响应
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(newRefreshToken);
        loginResponse.setTokenType("Bearer");
        loginResponse.setUser(user);

        return loginResponse;
    }

    @Override
    public boolean logout(String token) {
        // 添加token到黑名单
        if (StringUtils.hasText(token)) {
            try {
                // 获取token过期时间
                long expiration = jwtUtils.parseToken(token).getExpiration().getTime() - System.currentTimeMillis();
                if (expiration > 0) {
                    // 将token存入Redis黑名单
                    redisTemplate.opsForValue().set(
                            TOKEN_BLACKLIST_PREFIX + token,
                            "",
                            expiration,
                            TimeUnit.MILLISECONDS
                    );
                }
            } catch (Exception e) {
                // 忽略解析错误
            }
        }
        return true;
    }

    /**
     * 记录登录失败尝试
     * @param username 用户名
     */
    private void recordLoginAttempt(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + username;
        Integer attempts = (Integer) redisTemplate.opsForValue().get(attemptsKey);
        if (attempts == null) {
            attempts = 0;
        }
        attempts++;
        redisTemplate.opsForValue().set(attemptsKey, attempts, lockTimeMinutes, TimeUnit.MINUTES);

        // 达到最大尝试次数，锁定用户
        if (attempts >= maxLoginAttempts) {
            String lockedKey = USER_LOCKED_PREFIX + username;
            redisTemplate.opsForValue().set(lockedKey, "", lockTimeMinutes, TimeUnit.MINUTES);
        }
    }

    /**
     * 重置登录失败尝试次数
     * @param username 用户名
     */
    private void resetLoginAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + username;
        String lockedKey = USER_LOCKED_PREFIX + username;
        redisTemplate.delete(attemptsKey);
        redisTemplate.delete(lockedKey);
    }

    /**
     * 检查用户是否被锁定
     * @param username 用户名
     * @return 是否被锁定
     */
    private boolean isUserLocked(String username) {
        String lockedKey = USER_LOCKED_PREFIX + username;
        return redisTemplate.hasKey(lockedKey);
    }

    /**
     * 检查token是否在黑名单中
     * @param token token字符串
     * @return 是否在黑名单中
     */
    public boolean isTokenInBlacklist(String token) {
        String blacklistKey = TOKEN_BLACKLIST_PREFIX + token;
        return redisTemplate.hasKey(blacklistKey);
    }

    @Override
    public Object getCurrentUserInfo(String token) throws BusinessException {
        // 验证token
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(201, "token无效或已过期");
        }

        // 检查token是否在黑名单中
        if (isTokenInBlacklist(token)) {
            throw new BusinessException(201, "token已被注销");
        }

        // 从token中获取用户ID
        Integer userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
        if (userId == null) {
            throw new BusinessException(201, "token中无用户ID信息");
        }

        // 查询用户信息（包含角色）
        var userVo = userService.getUserById(userId);
        if (userVo == null) {
            throw new BusinessException(201, "用户不存在");
        }

        return userVo;
    }

    @Override
    public boolean updateCurrentUser(String token, User user) throws BusinessException {
        // 验证token
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(201, "token无效或已过期");
        }

        // 检查token是否在黑名单中
        if (isTokenInBlacklist(token)) {
            throw new BusinessException(201, "token已被注销");
        }

        // 从token中获取用户ID
        Integer userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
        if (userId == null) {
            throw new BusinessException(201, "token中无用户ID信息");
        }

        // 查询用户
        User currentUser = userService.getById(userId);

        if (currentUser == null) {
            throw new BusinessException(201, "用户不存在");
        }

        // 设置要更新的用户ID
        user.setId(currentUser.getId());
        // 更新时间
        user.setUpdatedTime(LocalDateTime.now());

        // 更新用户信息
        boolean updated = userService.updateById(user);
        if (!updated) {
            throw new BusinessException(201, "用户信息修改失败");
        }

        return true;
    }

    @Override
    public boolean updatePassword(String token, String oldPassword, String newPassword) throws BusinessException {
        // 验证token
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(201, "token无效或已过期");
        }

        // 检查token是否在黑名单中
        if (isTokenInBlacklist(token)) {
            throw new BusinessException(201, "token已被注销");
        }

        // 从token中获取用户ID
        Integer userId = (Integer) jwtUtils.getClaimFromToken(token, "userId");
        if (userId == null) {
            throw new BusinessException(201, "token中无用户ID信息");
        }

        // 查询用户
        User user = userService.getById(userId);

        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(201, "旧密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedTime(LocalDateTime.now());

        boolean updated = userService.updateById(user);
        if (!updated) {
            throw new BusinessException(201, "密码修改失败");
        }

        return true;
    }
}
