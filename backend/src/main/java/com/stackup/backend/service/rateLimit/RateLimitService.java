package com.stackup.backend.service.rateLimit;

import java.time.Duration;

import org.springframework.stereotype.Service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

@Service
public class RateLimitService {

    private final Cache<String, Bucket> cache = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofHours(1))
        .maximumSize(10_000)
        .build();

    
        public Bucket resolveUserBucket(String userId){
            return cache.get("user-" + userId, k -> createBucket(20, Duration.ofMinutes(1)));
        }

        public Bucket resolveIpBucket(String userId){
            return cache.get("ip-" + userId, k -> createBucket(10, Duration.ofMinutes(1)));
        }

        public Bucket createBucket(Integer capacity, Duration duration){
            Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillGreedy(capacity, duration)
                .build();

            return Bucket.builder().addLimit(limit).build();
        }
}
