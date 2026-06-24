package com.example.githubdashboard.controller;

import com.example.githubdashboard.dto.RepositoryDto;
import com.example.githubdashboard.service.GitHubApiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints for inspecting a GitHub user's repositories.
 *
 * Example: GET /api/users/octocat/repos
 */
@RestController
@RequestMapping("/api/users/{username}")
public class UserController {

    private final GitHubApiService gitHubApiService;

    public UserController(GitHubApiService gitHubApiService) {
        this.gitHubApiService = gitHubApiService;
    }

    @GetMapping("/repos")
    public List<RepositoryDto> getRepositories(@PathVariable String username) {
        return gitHubApiService.getUserRepositories(username);
    }
}
