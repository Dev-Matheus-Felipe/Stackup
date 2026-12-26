package com.stackup.backend.config;

import java.time.Duration;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
public class CacheConfig {
    
    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(10))
            .prefixCacheNameWith("stackup:")
            .disableCachingNullValues();

    RedisCacheConfiguration tagsConfig = defaults
        .entryTtl(Duration.ofHours(3));

     RedisCacheConfiguration topPostsConfig = defaults
        .entryTtl(Duration.ofHours(1));

    return RedisCacheManager.builder(connectionFactory)
        .cacheDefaults(defaults)
        .withInitialCacheConfigurations(Map.of("tags", tagsConfig, "topPosts", topPostsConfig))
        .build();
    }
}
