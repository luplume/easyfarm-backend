package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.entity.dto.UpdateCurrentUserReq;
import com.easyfarm.entity.dto.UpdatePasswordReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.LoginUserVo;
import com.easyfarm.service.IAuthService;
import com.easyfarm.utils.JwtUtils;
import com.easyfarm.utils.UserContext;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.User;
import com.easyfarm.service.IUserService;
import org.springframework.beans.BeanUtils;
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
        String username = loginRequest.getUsername();

        if (isUserLocked(username)) {
            throw new BusinessException(201, "登录失败次数过多，请" + lockTimeMinutes + "分钟后再试");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userService.getOne(queryWrapper);

        if (user == null) {
            recordLoginAttempt(username);
            throw new BusinessException(201, "用户不存在");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(201, "账号已禁用");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            recordLoginAttempt(username);
            throw new BusinessException(201, "密码错误");
        }

        resetLoginAttempts(username);

        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String accessToken = jwtUtils.generateToken(user.getUsername(), claims);
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername(), claims);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(refreshToken);
        loginResponse.setTokenType("Bearer");
        loginResponse.setUser(convertToLoginUserVo(user));

        return loginResponse;
    }

    @Override
    public void register(RegisterRequest registerRequest) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerRequest.getUsername());
        if (userService.count(queryWrapper) > 0) {
            throw new BusinessException(201, "用户名已存在");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setPhone(registerRequest.getPhone());
        user.setEmail(registerRequest.getEmail());
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        user.setIsDeleted(0);

        if (!userService.save(user)) {
            throw new BusinessException(201, "注册失败，请稍后重试");
        }
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(201, "刷新令牌无效");
        }

        if (isTokenInBlacklist(refreshToken)) {
            throw new BusinessException(201, "刷新令牌已被注销");
        }

        String tokenType = (String) jwtUtils.getClaimFromToken(refreshToken, "type");
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException(201, "请使用刷新令牌");
        }

        String username = jwtUtils.getSubjectFromToken(refreshToken);

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userService.getOne(queryWrapper);

        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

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
        } catch (Exception ignored) {
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String accessToken = jwtUtils.generateToken(user.getUsername(), claims);
        String newRefreshToken = jwtUtils.generateRefreshToken(user.getUsername(), claims);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(newRefreshToken);
        loginResponse.setTokenType("Bearer");
        loginResponse.setUser(convertToLoginUserVo(user));

        return loginResponse;
    }

    @Override
    public void logout() throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }
        
        String token = UserContext.getToken();
        if (StringUtils.hasText(token)) {
            long expiration = jwtUtils.parseToken(token).getExpiration().getTime() - System.currentTimeMillis();
            if (expiration > 0) {
                redisTemplate.opsForValue().set(
                        TOKEN_BLACKLIST_PREFIX + token,
                        "",
                        expiration,
                        TimeUnit.MILLISECONDS
                );
            }
        }
    }

    @Override
    public CurrentUserVo getCurrentUserInfo() throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        CurrentUserVo userVo = userService.getCurrentUserById(userId);
        if (userVo == null) {
            throw new BusinessException(201, "用户不存在");
        }

        return userVo;
    }

    @Override
    public void updateCurrentUser(UpdateCurrentUserReq req) throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        User currentUser = userService.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(201, "用户不存在");
        }

        if (StringUtils.hasText(req.getUsername()) && !req.getUsername().equals(currentUser.getUsername())) {
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, req.getUsername());
            queryWrapper.ne(User::getId, userId);
            if (userService.count(queryWrapper) > 0) {
                throw new BusinessException(201, "用户名已存在");
            }
        }

        BeanUtils.copyProperties(req, currentUser);
        currentUser.setUpdatedTime(LocalDateTime.now());

        boolean updated = userService.updateById(currentUser);
        if (!updated) {
            throw new BusinessException(201, "用户信息修改失败");
        }
    }

    @Override
    public void updatePassword(UpdatePasswordReq req) throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException(201, "旧密码错误");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        user.setUpdatedTime(LocalDateTime.now());

        boolean updated = userService.updateById(user);
        if (!updated) {
            throw new BusinessException(201, "密码修改失败");
        }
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

    private LoginUserVo convertToLoginUserVo(User user) {
        LoginUserVo vo = new LoginUserVo();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        return vo;
    }
}
