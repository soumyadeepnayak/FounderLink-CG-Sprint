package com.founderlink.teamservice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine cache configuration for Team Service.
 *
 * Cache names:
 *  - "teamMembers"         → all members (TTL 10 min)
 *  - "teamMemberById"      → by ID (TTL 15 min)
 *  - "teamMemberByEmail"   → by email (TTL 15 min)
 *  - "teamMembersByStartup"→ list by startup name (TTL 10 min)
 *  - "invitationsByEmail"  → list of invitations by member email (TTL 5 min)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "teamMembers", "teamMemberById", "teamMemberByEmail",
                "teamMembersByStartup", "invitationsByEmail"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(500)
                .recordStats());
        return manager;
    }
}
