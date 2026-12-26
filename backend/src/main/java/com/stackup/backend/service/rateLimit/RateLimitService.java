package com.stackup.backend.service.rateLimit;

import java.time.Duration;

import org.springframework.stereotype.Service;


import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;

@Service
public class RateLimitService {

    private final ProxyManager<String> proxyManager;

    private final BucketConfiguration config = BucketConfiguration.builder()
        .addLimit(Bandwidth.builder()
                .capacity(12)
                .refillGreedy(12, Duration.ofMinutes(1))
                .build())
        .build();

    public RateLimitService(ProxyManager<String> proxyManager) {
        this.proxyManager = proxyManager;
    }

    public boolean allow(String clienteId) {
        Bucket bucket = proxyManager.builder()
                .build("rate-limit:" + clienteId, () -> config);
        return bucket.tryConsume(1);
    }
}