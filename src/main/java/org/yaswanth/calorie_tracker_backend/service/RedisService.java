package org.yaswanth.calorie_tracker_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void save(String key, String value,int expiryTime) {
        redisTemplate.opsForValue()
                .set(key, value, Duration.ofMinutes(expiryTime));
    }

    public String get(String key) {

        Object value = redisTemplate.opsForValue()
                .get(key);

        return value != null ? value.toString() : null;
    }

    public void delete(String key) {

        redisTemplate.delete(key);
    }

}
