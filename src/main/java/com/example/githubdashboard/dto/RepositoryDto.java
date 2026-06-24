package com.example.githubdashboard.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Subset of fields GitHub returns for a repository.
 * @JsonIgnoreProperties lets us ignore the dozens of fields we don't care about.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RepositoryDto(
        Long id,
        String name,
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("html_url") String htmlUrl,
        String language,
        @JsonProperty("stargazers_count") Integer stars,
        @JsonProperty("forks_count") Integer forks,
        @JsonProperty("open_issues_count") Integer openIssues,
        @JsonProperty("watchers_count") Integer watchers,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt,
        @JsonProperty("pushed_at") String pushedAt,
        Boolean fork,
        Boolean archived,
        OwnerDto owner
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OwnerDto(
            String login,
            @JsonProperty("avatar_url") String avatarUrl,
            @JsonProperty("html_url") String htmlUrl
    ) {
    }
}
