package com.example.githubdashboard.service;

import com.example.githubdashboard.dto.ContributorDto;
import com.example.githubdashboard.dto.IssueDto;
import com.example.githubdashboard.dto.RepoSummaryDto;
import com.example.githubdashboard.dto.RepositoryDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepoSummaryServiceTest {

    @Mock
    private GitHubApiService gitHubApiService;

    @InjectMocks
    private RepoSummaryService repoSummaryService;

    @Test
    void getSummary_aggregatesRepoContributorsAndIssueCounts() {
        RepositoryDto repo = new RepositoryDto(
                1L, "spring-boot", "spring-projects/spring-boot", "Spring Boot helps you create apps.",
                "https://github.com/spring-projects/spring-boot", "Java",
                75000, 40000, 12, 2000,
                "2012-10-19T15:02:57Z", "2024-01-01T00:00:00Z", "2024-01-01T00:00:00Z",
                false, false,
                new RepositoryDto.OwnerDto("spring-projects", "https://avatar.url", "https://github.com/spring-projects")
        );

        List<ContributorDto> contributors = List.of(
                new ContributorDto("alice", "url1", "https://github.com/alice", 500),
                new ContributorDto("bob", "url2", "https://github.com/bob", 900),
                new ContributorDto("carol", "url3", "https://github.com/carol", 300)
        );

        List<IssueDto> openItems = List.of(
                new IssueDto(1L, 1, "Bug report", "open", "url", "2024-01-01T00:00:00Z", "2024-01-01T00:00:00Z", null, null, List.of(), null),
                new IssueDto(2L, 2, "Add feature", "open", "url", "2024-01-01T00:00:00Z", "2024-01-01T00:00:00Z", null, null, List.of(), new Object())
        );

        when(gitHubApiService.getRepository("spring-projects", "spring-boot")).thenReturn(repo);
        when(gitHubApiService.getContributors("spring-projects", "spring-boot")).thenReturn(contributors);
        when(gitHubApiService.getIssues("spring-projects", "spring-boot", "open")).thenReturn(openItems);

        RepoSummaryDto summary = repoSummaryService.getSummary("spring-projects", "spring-boot");

        assertThat(summary.fullName()).isEqualTo("spring-projects/spring-boot");
        assertThat(summary.stars()).isEqualTo(75000);
        assertThat(summary.openIssueCount()).isEqualTo(1);
        assertThat(summary.openPrCount()).isEqualTo(1);
        // Top contributor should be bob (900 contributions), sorted descending
        assertThat(summary.topContributors().get(0).login()).isEqualTo("bob");
    }
}
