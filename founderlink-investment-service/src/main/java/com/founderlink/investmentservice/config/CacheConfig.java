package com.founderlink.investmentservice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine cache configuration for Investment Service.
 *
 * Cache names:
 *  - "investments"         → all investments (TTL 5 min)
 *  - "investmentById"      → by ID (TTL 10 min)
 *  - "investmentsByStatus" → list by status (TTL 5 min - changes frequently)
 *  - "investmentsByInvestor"→ by investor email (TTL 10 min)
 *  - "investmentsByFounder" → by founder email (TTL 10 min)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "investments", "investmentById",
                "investmentsByStatus", "investmentsByInvestor", "investmentsByFounder"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(500)
                .recordStats());
        return manager;
    }
}
