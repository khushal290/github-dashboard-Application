package com.example.githubdashboard.controller;

import com.example.githubdashboard.dto.ContributorDto;
import com.example.githubdashboard.dto.IssueDto;
import com.example.githubdashboard.dto.RepoSummaryDto;
import com.example.githubdashboard.dto.RepositoryDto;
import com.example.githubdashboard.service.GitHubApiService;
import com.example.githubdashboard.service.RepoSummaryService;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints for inspecting a single GitHub repository.
 *
 * Examples:
 *   GET /api/repos/spring-projects/spring-boot
 *   GET /api/repos/spring-projects/spring-boot/summary
 *   GET /api/repos/spring-projects/spring-boot/contributors
 *   GET /api/repos/spring-projects/spring-boot/issues?state=open
 */
@RestController
@RequestMapping("/api/repos/{owner}/{repo}")
@Validated
public class RepositoryController {

    private final GitHubApiService gitHubApiService;
    private final RepoSummaryService repoSummaryService;

    public RepositoryController(GitHubApiService gitHubApiService, RepoSummaryService repoSummaryService) {
        this.gitHubApiService = gitHubApiService;
        this.repoSummaryService = repoSummaryService;
    }

    @GetMapping
    public RepositoryDto getRepository(@PathVariable String owner, @PathVariable String repo) {
        return gitHubApiService.getRepository(owner, repo);
    }

    @GetMapping("/summary")
    public RepoSummaryDto getSummary(@PathVariable String owner, @PathVariable String repo) {
        return repoSummaryService.getSummary(owner, repo);
    }

    @GetMapping("/contributors")
    public List<ContributorDto> getContributors(@PathVariable String owner, @PathVariable String repo) {
        return gitHubApiService.getContributors(owner, repo);
    }

    @GetMapping("/issues")
    public List<IssueDto> getIssues(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "open") @Pattern(regexp = "open|closed|all") String state) {
        return gitHubApiService.getIssues(owner, repo, state);
    }
}
