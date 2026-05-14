package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.common.Constants;
import com.easyfarm.common.ErrorCode;
import com.easyfarm.entity.Consumer;
import com.easyfarm.entity.User;
import com.easyfarm.entity.UserRole;
import com.easyfarm.entity.dto.LoginRequest;
import com.easyfarm.entity.dto.LoginResponse;
import com.easyfarm.entity.dto.RegisterRequest;
import com.easyfarm.entity.vo.LoginUserVo;
import com.easyfarm.mapper.ConsumerMapper;
import com.easyfarm.security.SecurityConstants;
import com.easyfarm.security.TokenService;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.IAuthService;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.service.IUserService;
import com.easyfarm.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final IUserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final TokenService tokenService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ConsumerMapper consumerMapper;
    private final IUserRoleService userRoleService;

    @Value("${spring.security.login.max-attempts}")
    private int maxLoginAttempts;

    @Value("${spring.security.login.lock-time-minutes}")
    private int lockTimeMinutes;

    @Override
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();

        checkUserLocked(username);

        User user = findUserByUsername(username);
        if (user == null) {
            recordLoginAttempt(username);
            throw ErrorCode.USER_NOT_FOUND.asException();
        }

        if (user.getStatus() == 0) {
            throw ErrorCode.USER_DISABLED.asException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            recordLoginAttempt(username);
            throw ErrorCode.PASSWORD_ERROR.asException();
        }

        resetLoginAttempts(username);
        updateLastLoginTime(user);

        return buildLoginResponse(user);
    }

    @Override
    public void register(RegisterRequest request) {
        if (existsByUsername(request.getUsername())) {
            throw ErrorCode.USERNAME_EXISTS.asException();
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        user.setIsDeleted(0);

        if (!userService.save(user)) {
            throw ErrorCode.BUSINESS_ERROR.asException("注册失败，请稍后重试");
        }

        // 自动创建消费者记录
        Consumer consumer = new Consumer();
        consumer.setUserId(user.getId());
        consumer.setNickname(request.getUsername());
        consumer.setCreatedTime(LocalDateTime.now());
        consumer.setUpdatedTime(LocalDateTime.now());
        consumerMapper.insert(consumer);

        UserRole consumerRole = new UserRole();
        consumerRole.setUserId(user.getId());
        consumerRole.setRoleId(Constants.ROLE_CONSUMER_ID);
        consumerRole.setCreatedTime(LocalDateTime.now());
        consumerRole.setUpdatedTime(LocalDateTime.now());
        userRoleService.save(consumerRole);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw ErrorCode.TOKEN_INVALID.asException();
        }

        if (tokenService.isInBlacklist(refreshToken)) {
            throw ErrorCode.TOKEN_BLACKLISTED.asException();
        }

        String tokenType = (String) jwtUtils.getClaimFromToken(refreshToken, "type");
        if (!SecurityConstants.REFRESH_TOKEN_TYPE.equals(tokenType)) {
            throw ErrorCode.REFRESH_TOKEN_REQUIRED.asException();
        }

        String username = jwtUtils.getSubjectFromToken(refreshToken);
        User user = findUserByUsername(username);
        if (user == null) {
            throw ErrorCode.USER_NOT_FOUND.asException();
        }

        tokenService.addToBlacklist(refreshToken);
        return buildLoginResponse(user);
    }

    @Override
    public void logout() {
        String token = UserContext.getToken();
        if (token != null) {
            tokenService.addToBlacklist(token);
        }
    }

    private void checkUserLocked(String username) {
        String key = SecurityConstants.USER_LOCKED_PREFIX + username;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw ErrorCode.USER_LOCKED.asException();
        }
    }

    private User findUserByUsername(String username) {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        query.eq(User::getUsername, username);
        return userService.getOne(query);
    }

    private boolean existsByUsername(String username) {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        query.eq(User::getUsername, username);
        return userService.count(query) > 0;
    }

    private void recordLoginAttempt(String username) {
        String key = SecurityConstants.LOGIN_ATTEMPTS_PREFIX + username;
        Integer attempts = (Integer) redisTemplate.opsForValue().get(key);
        attempts = (attempts == null) ? 1 : attempts + 1;

        redisTemplate.opsForValue().set(key, attempts, lockTimeMinutes, TimeUnit.MINUTES);

        if (attempts >= maxLoginAttempts) {
            String lockedKey = SecurityConstants.USER_LOCKED_PREFIX + username;
            redisTemplate.opsForValue().set(lockedKey, "", lockTimeMinutes, TimeUnit.MINUTES);
        }
    }

    private void resetLoginAttempts(String username) {
        redisTemplate.delete(SecurityConstants.LOGIN_ATTEMPTS_PREFIX + username);
        redisTemplate.delete(SecurityConstants.USER_LOCKED_PREFIX + username);
    }

    private void updateLastLoginTime(User user) {
        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());

        String accessToken = jwtUtils.generateToken(user.getUsername(), claims);
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername(), claims);

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setUser(convertToLoginUserVo(user));
        return response;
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

        // 查询消费者ID
        LambdaQueryWrapper<Consumer> consumerQuery = new LambdaQueryWrapper<>();
        consumerQuery.eq(Consumer::getUserId, user.getId());
        Consumer consumer = consumerMapper.selectOne(consumerQuery);
        if (consumer != null) {
            vo.setConsumerId(consumer.getId());
        }

        return vo;
    }
}
