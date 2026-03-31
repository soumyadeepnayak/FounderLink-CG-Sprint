package com.founderlink.messagingservice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine cache configuration for Messaging Service.
 *
 * Cache names:
 *  - "messageById"    → single message by ID (TTL 15 min)
 *  - "messagesBySender"   → inbox sent by a user (TTL 3 min - refreshed often)
 *  - "messagesByReceiver" → inbox received by a user (TTL 3 min)
 *  - "conversation"   → conversation thread between two users (TTL 3 min)
 *
 * Note: "allMessages" is intentionally NOT cached (admin-only, large dataset).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "messageById", "messagesBySender", "messagesByReceiver", "conversation"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(3, TimeUnit.MINUTES)
                .maximumSize(2000)
                .recordStats());
        return manager;
    }
}
