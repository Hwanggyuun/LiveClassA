package com.liveclassassignment.infrastructure.lock;

import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisLockManager {

    private static final Duration RETRY_INTERVAL = Duration.ofMillis(50);
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            end
            return 0
            """,
            Long.class
    );

    private final StringRedisTemplate redisTemplate;

    public <T> T executeWithLock(String key, Duration waitTime, Duration leaseTime, Supplier<T> action) {
        String token = UUID.randomUUID().toString();
        acquire(key, token, waitTime, leaseTime);

        try {
            return action.get();
        } finally {
            redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(key), token);
        }
    }

    private void acquire(String key, String token, Duration waitTime, Duration leaseTime) {
        Instant deadline = Instant.now().plus(waitTime);

        while (!Instant.now().isAfter(deadline)) {
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, leaseTime);
            if (Boolean.TRUE.equals(acquired)) {
                return;
            }
            sleep();
        }

        throw new CustomException(ErrorCode.LOCK_ACQUIRE_FAILED);
    }

    private void sleep() {
        try {
            Thread.sleep(RETRY_INTERVAL.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(ErrorCode.LOCK_INTERRUPTED, e);
        }
    }
}
