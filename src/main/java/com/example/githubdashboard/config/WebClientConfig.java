package com.example.githubdashboard.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configures the WebClient used to talk to the GitHub REST API.
 *
 * If github.api.token is set (via GITHUB_TOKEN env var), requests are
 * authenticated, which raises the rate limit from 60/hr to 5000/hr and
 * allows access to private repos the token has permission for.
 */
@Configuration
@EnableConfigurationProperties(GitHubProperties.class)
public class WebClientConfig {

    @Bean
    public WebClient githubWebClient(GitHubProperties properties) {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(properties.api().baseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .defaultHeader(HttpHeaders.USER_AGENT, "github-dashboard-app");

        String token = properties.api().token();
        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        return builder.build();
    }
}
