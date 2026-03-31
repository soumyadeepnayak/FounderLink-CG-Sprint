package com.founderlink.notificationservice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine cache configuration for Notification Service.
 *
 * Cache names:
 *  - "notificationById"      → single notification by ID (TTL 10 min)
 *  - "notificationsByUser"   → all notifications for a user (TTL 2 min - refreshes fast)
 *  - "unreadByUser"          → unread-only list per user (TTL 1 min - very dynamic)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "notificationById", "notificationsByUser", "unreadByUser"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(2, TimeUnit.MINUTES)
                .maximumSize(1000)
                .recordStats());
        return manager;
    }
}
