# GitHub Dashboard

A Spring Boot backend that fetches data from the GitHub REST API (repositories,
contributors, issues) and exposes it through its own clean, cached REST endpoints.

## Stack

- Java 17, Spring Boot 3.3
- Spring WebFlux's `WebClient` for calling the GitHub API
- Spring Cache + Caffeine (in-memory cache, avoids burning GitHub's rate limit)
- Spring Validation, Spring Actuator
- JUnit 5, Mockito, AssertJ for tests

## Project layout

```
src/main/java/com/example/githubdashboard/
├── GithubDashboardApplication.java   # main class
├── config/
│   ├── GitHubProperties.java         # binds github.* config from application.yml
│   ├── WebClientConfig.java          # WebClient bean, auth header if token set
│   └── CacheConfig.java              # Caffeine cache manager
├── controller/
│   ├── RepositoryController.java     # /api/repos/{owner}/{repo}/...
│   └── UserController.java           # /api/users/{username}/...
├── service/
│   ├── GitHubApiService.java         # raw calls to api.github.com (cached)
│   └── RepoSummaryService.java       # aggregates multiple calls into one summary
├── dto/                              # response shapes (GitHub's + our own)
└── exception/                        # custom exceptions + global error handler
```

## Running it

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

### Authenticating against GitHub (recommended)

Unauthenticated requests to the GitHub API are capped at **60 requests/hour**.
Set a personal access token to raise that to **5,000/hour**:

```bash
export GITHUB_TOKEN=ghp_yourtoken
mvn spring-boot:run
```

A token with no scopes selected is enough for public repo data.

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/repos/{owner}/{repo}` | Raw repository info |
| GET | `/api/repos/{owner}/{repo}/summary` | Aggregated summary: stars, forks, open issue/PR counts, top 5 contributors |
| GET | `/api/repos/{owner}/{repo}/contributors` | Top contributors by commit count |
| GET | `/api/repos/{owner}/{repo}/issues?state=open\|closed\|all` | Issues (default `open`) |
| GET | `/api/users/{username}/repos` | A user's repositories, sorted by most recently updated |
| GET | `/actuator/health` | Health check |

### Example

```bash
curl http://localhost:8080/api/repos/spring-projects/spring-boot/summary
```

```json
{
  "fullName": "spring-projects/spring-boot",
  "description": "Spring Boot helps you create Spring-powered, production-grade applications.",
  "htmlUrl": "https://github.com/spring-projects/spring-boot",
  "primaryLanguage": "Java",
  "stars": 75000,
  "forks": 40000,
  "watchers": 2000,
  "openIssueCount": 12,
  "openPrCount": 1,
  "createdAt": "2012-10-19T15:02:57Z",
  "lastPushedAt": "2024-01-01T00:00:00Z",
  "topContributors": [
    { "login": "bob", "avatarUrl": "...", "htmlUrl": "...", "contributions": 900 }
  ]
}
```

## Caching

Responses are cached in-memory (Caffeine) for 10 minutes by default
(`github.cache.ttl-minutes` in `application.yml`). This means repeated
requests for the same repo/user within that window don't hit GitHub at all —
important since GitHub's rate limit is shared across all endpoints you call.

## Error handling

- `404` from GitHub → mapped to a clean `404` with a JSON error body
- `403`/rate-limited → mapped to `429` with a message suggesting `GITHUB_TOKEN`
- All errors return a consistent shape:

```json
{
  "timestamp": "2024-01-01T00:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Repository not found: foo/bar",
  "path": "/api/repos/foo/bar"
}
```

## Tests

```bash
mvn test
```

Includes a Spring context smoke test and a unit test for the aggregation
logic in `RepoSummaryService` (mocking `GitHubApiService`, no real network
calls).

## Ideas to extend this

- Add commit activity / language breakdown endpoints (`/stats/commit_activity`, `/languages`)
- Persist fetched data in Postgres instead of (or alongside) the in-memory cache
- Add pagination support for `/issues` and `/users/{username}/repos`
- Add a `/compare?repos=a/b,c/d` endpoint to compare multiple repos side by side
- Wire up GitHub webhooks to push updates instead of polling
