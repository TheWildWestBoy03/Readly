package com.example.api_gateway.service;

import com.example.api_gateway.config.RateLimiterLuaScript;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SlidingWindowRateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    public SlidingWindowRateLimiter( @Qualifier("stringRedisTemplateForScripts")
            RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean allowRequest(
            String identifier,
            int limit,
            long windowMs) {

        String key = "rate:limit:" + identifier;

        Long result = redisTemplate.execute(
                RateLimiterLuaScript.SCRIPT,
                List.of(key),
                String.valueOf(System.currentTimeMillis()),
                String.valueOf(windowMs),
                String.valueOf(limit)
        );

        return result != null && result == 1;
    }
}