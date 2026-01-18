package com.example.api_gateway.config;

import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
public class RateLimiterLuaScript {

    public static final RedisScript<Long> SCRIPT =
            RedisScript.of("""
            local key = KEYS[1]
            local now = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])
            local limit = tonumber(ARGV[3])

            redis.call("ZREMRANGEBYSCORE", key, 0, now - window)
            local count = redis.call("ZCARD", key)

            if count >= limit then
                return 0
            end

            redis.call("ZADD", key, now, now .. "-" .. math.random())
            redis.call("PEXPIRE", key, window)
            return 1
        """, Long.class);
}
