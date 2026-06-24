package com.example.githubdashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class GithubDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(GithubDashboardApplication.class, args);
    }

}
