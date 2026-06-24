package com.example.githubdashboard.dto;

import java.util.List;

/**
 * Our own aggregated view of a repository: basic info plus computed stats
 * pulled together from multiple GitHub API calls.
 */
public record RepoSummaryDto(
        String fullName,
        String description,
        String htmlUrl,
        String primaryLanguage,
        int stars,
        int forks,
        int watchers,
        int openIssueCount,
        int openPrCount,
        String createdAt,
        String lastPushedAt,
        List<ContributorDto> topContributors
) {
}
