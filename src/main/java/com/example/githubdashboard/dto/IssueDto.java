package com.example.githubdashboard.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IssueDto(
        Long id,
        Integer number,
        String title,
        String state,
        @JsonProperty("html_url") String htmlUrl,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt,
        @JsonProperty("closed_at") String closedAt,
        UserDto user,
        List<LabelDto> labels,
        // GitHub's issues endpoint also returns PRs; this field is non-null only for PRs
        @JsonProperty("pull_request") Object pullRequest
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserDto(String login, @JsonProperty("avatar_url") String avatarUrl) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LabelDto(String name, String color) {
    }

    public boolean isPullRequest() {
        return pullRequest != null;
    }
}
