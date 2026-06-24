package com.example.githubdashboard.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caches GitHub API responses in-memory so repeated requests for the same
 * resource don't burn through GitHub's rate limit (60/hr unauthenticated,
 * 5000/hr authenticated).
 */
@Configuration
@EnableConfigurationProperties(GitHubProperties.class)
public class CacheConfig {

    @Bean
    public CacheManager cacheManager(GitHubProperties properties) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "repository", "repositories", "contributors", "issues", "commitActivity"
        );
        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .expireAfterWrite(properties.cache().ttlMinutes(), TimeUnit.MINUTES)
                        .maximumSize(500)
        );
        return cacheManager;
    }
}
