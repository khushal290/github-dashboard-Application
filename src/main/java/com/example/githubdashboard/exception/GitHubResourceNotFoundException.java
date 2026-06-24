package com.example.githubdashboard.exception;

public class GitHubResourceNotFoundException extends RuntimeException {

    public GitHubResourceNotFoundException(String message) {
        super(message);
    }
}
