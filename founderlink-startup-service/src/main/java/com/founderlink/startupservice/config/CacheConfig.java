package com.founderlink.startupservice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine cache configuration for Startup Service.
 *
 * Cache names:
 *  - "startups"          → all startups (TTL 5 min)
 *  - "startupById"       → by ID (TTL 15 min)
 *  - "startupByName"     → by name (TTL 15 min)
 *  - "startupsByFounder" → list by founder email (TTL 10 min)
 *  - "startupsByIndustry"→ list by industry (TTL 10 min)
 *  - "startupsByStage"   → list by funding stage (TTL 10 min)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "startups", "startupById", "startupByName",
                "startupsByFounder", "startupsByIndustry", "startupsByStage"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(1000)
                .recordStats());
        return manager;
    }
}
