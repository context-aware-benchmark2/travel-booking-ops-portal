package com.travel.bookingopsportal.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RedisAccessTokenStore {

    private static final String ACCESS_TOKEN_KEY_PREFIX = "access-token:";
    private final StringRedisTemplate redisTemplate;

    public RedisAccessTokenStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String keyForEmail(String email) {
        return ACCESS_TOKEN_KEY_PREFIX + email;
    }

    public void storeToken(String email, String accessToken) {
        redisTemplate.opsForValue().set(keyForEmail(email), accessToken);
    }

    public String getToken(String email) {
        return redisTemplate.opsForValue().get(keyForEmail(email));
    }

    public boolean hasToken(String email) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(keyForEmail(email)));
    }

    public boolean matchesToken(String email, String presentedAccessToken) {
        String storedAccessToken = getToken(email);
        return storedAccessToken != null && storedAccessToken.equals(presentedAccessToken);
    }

    public void removeToken(String email) {
        redisTemplate.delete(keyForEmail(email));
    }

    public int activeTokenCount() {
        Set<String> keys = redisTemplate.keys(ACCESS_TOKEN_KEY_PREFIX + "*");
        return keys == null ? 0 : keys.size();
    }
}
