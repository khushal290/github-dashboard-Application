package com.example.githubdashboard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "github.api.token=")
class GithubDashboardApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts up cleanly with all beans wired.
    }

}
