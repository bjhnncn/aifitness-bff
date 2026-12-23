package com.aifitness.bff.config;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;
@Configuration
@EnableCaching
public class CacheConfig {
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("bodyParts");
        manager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(Duration.ofHours(1)));
        // Exercise animations rarely change: long TTL, bounded size to protect RapidAPI quota and memory.
        manager.registerCustomCache("exerciseImages", Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofDays(7))
                .build());
        return manager;
    }
}