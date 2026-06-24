package com.example.githubdashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "github")
public record GitHubProperties(Api api, Cache cache) {

    public record Api(String baseUrl, String token) {
    }

    public record Cache(long ttlMinutes) {
    }
}
