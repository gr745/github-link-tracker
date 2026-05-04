package backend.academy.linktracker.scrapper.api.github;

import backend.academy.linktracker.scrapper.api.github.apidto.ApiIssue;
import backend.academy.linktracker.scrapper.errors.BadRequestException;
import backend.academy.linktracker.scrapper.errors.ResourceErrorException;
import backend.academy.linktracker.scrapper.errors.ServerErrorException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GitHubClient {
    private final RestClient restClient;

    public GitHubClient(@Qualifier("github") RestClient restClient) {
        this.restClient = restClient;
    }

    public ResponseEntity<List<ApiIssue>> fetchIssues(String owner, String repo, OffsetDateTime since) {

        OffsetDateTime sinceWithBuffer = (since != null) ? since.minusMinutes(5) : null;

        String url = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues")
                .queryParam("state", "all")
                .queryParam("sort", "created")
                .queryParam("direction", "desc")
                .queryParam("per_page", 100)
                .queryParamIfPresent(
                        "since", Optional.ofNullable(sinceWithBuffer).map(s -> s.toInstant()
                                .toString()))
                .buildAndExpand(owner, repo)
                .toUriString();

        return restClient.get().uri(url).retrieve().toEntity(new ParameterizedTypeReference<List<ApiIssue>>() {});
    }

    public void checkRepoExists(String owner, String repo) {
        try {
            restClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.NotFound e) {
            throw new BadRequestException("Repository not found: " + owner + "/" + repo);

        } catch (HttpClientErrorException.BadRequest e) {
            String apiMsg = extractErrorMessage(e);
            throw new BadRequestException("Bad Request: Invalid link or parameters. API says: " + apiMsg);

        } catch (HttpServerErrorException e) {
            throw new ResourceErrorException(
                    "API Error: GitHub servers are down or failing. Status: " + e.getStatusCode());

        } catch (ResourceAccessException e) {
            throw new ServerErrorException("Server/Network Error: No internet connection or GitHub is unreachable");

        } catch (Exception e) {
            throw new RuntimeException("Unexpected Error: " + e.getMessage());
        }
    }

    private String extractErrorMessage(HttpClientErrorException e) {
        try {
            return e.getResponseBodyAs(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .getOrDefault("message", e.getMessage())
                    .toString();
        } catch (Exception ex) {
            return e.getMessage();
        }
    }
}
