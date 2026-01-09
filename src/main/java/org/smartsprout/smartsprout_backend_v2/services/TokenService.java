package org.smartsprout.smartsprout_backend_v2.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenService {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    @Value("${jwt.redis.prefix}")
    private String tokenPrefix;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    @Autowired
    public TokenService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    public void saveToken(String token, String userId) {
        String key = tokenPrefix + token;
        // Lưu token với TTL (milliseconds -> seconds)
        redisTemplate.opsForValue().set(key, userId, expiration, TimeUnit.MILLISECONDS);
    }
    
    public boolean isTokenValid(String token) {
        String key = tokenPrefix + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    public String getUserIdFromToken(String token) {
        String key = tokenPrefix + token;
        return redisTemplate.opsForValue().get(key);
    }
    
    public void deleteToken(String token) {
        String key = tokenPrefix + token;
        redisTemplate.delete(key);
    }
    
    public void refreshToken(String token) {
        String key = tokenPrefix + token;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            String userId = redisTemplate.opsForValue().get(key);
            if (userId != null) {
                // Refresh TTL
                redisTemplate.opsForValue().set(key, userId, expiration, TimeUnit.MILLISECONDS);
            }
        }
    }
}

