package com.easyfarm.service.impl;

import com.easyfarm.service.ITokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenServiceImpl implements ITokenService {

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean isTokenInBlacklist(String token) {
        String blacklistKey = TOKEN_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey));
    }

    @Override
    public void addToBlacklist(String token, long expirationMs) {
        if (expirationMs > 0) {
            String blacklistKey = TOKEN_BLACKLIST_PREFIX + token;
            redisTemplate.opsForValue().set(blacklistKey, "", expirationMs, TimeUnit.MILLISECONDS);
        }
    }
}
