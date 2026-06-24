package com.example.githubdashboard.service;

import com.example.githubdashboard.dto.ContributorDto;
import com.example.githubdashboard.dto.IssueDto;
import com.example.githubdashboard.dto.RepositoryDto;
import com.example.githubdashboard.exception.GitHubResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Talks directly to the GitHub REST API. Each public method corresponds
 * to one logical GitHub resource. Results are cached (see CacheConfig)
 * to avoid burning through GitHub's rate limit.
 */
@Service
public class GitHubApiService {

    private static final Logger log = LoggerFactory.getLogger(GitHubApiService.class);

    private final WebClient githubWebClient;

    public GitHubApiService(WebClient githubWebClient) {
        this.githubWebClient = githubWebClient;
    }

    @Cacheable(value = "repository", key = "#owner + '/' + #repo")
    public RepositoryDto getRepository(String owner, String repo) {
        log.info("Fetching repository {}/{} from GitHub API", owner, repo);
        return githubWebClient.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .onStatus(status -> status.value() == 404, response ->
                        Mono.error(new GitHubResourceNotFoundException(
                                "Repository not found: " + owner + "/" + repo)))
                .bodyToMono(RepositoryDto.class)
                .block();
    }

    @Cacheable(value = "repositories", key = "#username")
    public List<RepositoryDto> getUserRepositories(String username) {
        log.info("Fetching repositories for user {} from GitHub API", username);
        return githubWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/users/{username}/repos")
                        .queryParam("sort", "updated")
                        .queryParam("per_page", 50)
                        .build(username))
                .retrieve()
                .onStatus(status -> status.value() == 404, response ->
                        Mono.error(new GitHubResourceNotFoundException(
                                "User not found: " + username)))
                .bodyToFlux(RepositoryDto.class)
                .collectList()
                .block();
    }

    @Cacheable(value = "contributors", key = "#owner + '/' + #repo")
    public List<ContributorDto> getContributors(String owner, String repo) {
        log.info("Fetching contributors for {}/{} from GitHub API", owner, repo);
        try {
            return githubWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repo}/contributors")
                            .queryParam("per_page", 25)
                            .build(owner, repo))
                    .retrieve()
                    .bodyToFlux(ContributorDto.class)
                    .collectList()
                    .block();
        } catch (WebClientResponseException.Conflict e) {
            // GitHub returns 409 when the repo is empty (no commits yet)
            log.warn("Repo {}/{} has no contributors (empty repository)", owner, repo);
            return List.of();
        }
    }

    @Cacheable(value = "issues", key = "#owner + '/' + #repo + '/' + #state")
    public List<IssueDto> getIssues(String owner, String repo, String state) {
        log.info("Fetching {} issues for {}/{} from GitHub API", state, owner, repo);
        return githubWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/issues")
                        .queryParam("state", state)
                        .queryParam("per_page", 100)
                        .build(owner, repo))
                .retrieve()
                .onStatus(status -> status.value() == 404, response ->
                        Mono.error(new GitHubResourceNotFoundException(
                                "Repository not found: " + owner + "/" + repo)))
                .bodyToFlux(IssueDto.class)
                .collectList()
                .block();
    }
}
