package com.easyfarm.security;

import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtUtils jwtUtils;

    public boolean isInBlacklist(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String key = SecurityConstants.TOKEN_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void addToBlacklist(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        try {
            Claims claims = jwtUtils.parseToken(token);
            long expiration = claims.getExpiration().getTime() - System.currentTimeMillis();
            if (expiration > 0) {
                String key = SecurityConstants.TOKEN_BLACKLIST_PREFIX + token;
                redisTemplate.opsForValue().set(key, "", expiration, TimeUnit.MILLISECONDS);
                log.debug("Token已加入黑名单，剩余有效期: {}ms", expiration);
            }
        } catch (Exception e) {
            log.warn("Token解析失败，无法加入黑名单: {}", e.getMessage());
        }
    }

    public boolean validate(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        if (isInBlacklist(token)) {
            log.warn("Token在黑名单中");
            return false;
        }
        return jwtUtils.validateToken(token);
    }

    public String extractToken(String bearerToken) {
        return jwtUtils.extractTokenFromBearer(bearerToken);
    }
}
