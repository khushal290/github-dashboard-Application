package com.example.githubdashboard.service;

import com.example.githubdashboard.dto.ContributorDto;
import com.example.githubdashboard.dto.IssueDto;
import com.example.githubdashboard.dto.RepoSummaryDto;
import com.example.githubdashboard.dto.RepositoryDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Builds aggregated views on top of the raw GitHub API data fetched by
 * GitHubApiService. This is the "value-add" layer: instead of the client
 * making 3 separate calls and stitching results together themselves,
 * we do it once on the server.
 */
@Service
public class RepoSummaryService {

    private static final int TOP_CONTRIBUTORS_LIMIT = 5;

    private final GitHubApiService gitHubApiService;

    public RepoSummaryService(GitHubApiService gitHubApiService) {
        this.gitHubApiService = gitHubApiService;
    }

    public RepoSummaryDto getSummary(String owner, String repo) {
        RepositoryDto repository = gitHubApiService.getRepository(owner, repo);
        List<ContributorDto> contributors = gitHubApiService.getContributors(owner, repo);
        List<IssueDto> openItems = gitHubApiService.getIssues(owner, repo, "open");

        long openPrCount = openItems.stream().filter(IssueDto::isPullRequest).count();
        long openIssueCount = openItems.size() - openPrCount;

        List<ContributorDto> topContributors = contributors.stream()
                .sorted((a, b) -> Integer.compare(b.contributions(), a.contributions()))
                .limit(TOP_CONTRIBUTORS_LIMIT)
                .toList();

        return new RepoSummaryDto(
                repository.fullName(),
                repository.description(),
                repository.htmlUrl(),
                repository.language(),
                nullToZero(repository.stars()),
                nullToZero(repository.forks()),
                nullToZero(repository.watchers()),
                (int) openIssueCount,
                (int) openPrCount,
                repository.createdAt(),
                repository.pushedAt(),
                topContributors
        );
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }
}
