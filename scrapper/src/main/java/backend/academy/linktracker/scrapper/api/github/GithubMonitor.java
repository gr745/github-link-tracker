package backend.academy.linktracker.scrapper.api.github;

import backend.academy.linktracker.scrapper.api.UrlParser;
import backend.academy.linktracker.scrapper.api.github.apidto.ApiIssue;
import backend.academy.linktracker.scrapper.api.github.dto.GitHubEventDTO;
import backend.academy.linktracker.scrapper.services.UpdateMonitor;
import backend.academy.linktracker.scrapper.services.UrlType;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubMonitor implements UpdateMonitor {

    private final GitHubClient apiClient;
    private final UrlParser urlParser;
    private final GithubMapper mapper;

    public void checkLink(String repoUrl) {
        var info = urlParser.parseGitHubUrl(repoUrl);
        apiClient.checkRepoExists(info.getOwner(), info.getRepo());
    }

    @Override
    public List<GitHubEventDTO> getEvents(String url, OffsetDateTime since) {
        var info = urlParser.parseGitHubUrl(url);

        var response = apiClient.fetchIssues(info.getOwner(), info.getRepo(), since);
        List<ApiIssue> items = response.getBody();

        return items.stream()
                .map(item -> mapper.mapToDto(item, item.isPullRequest() ? "PR" : "Issue", url))
                .toList();
    }

    @Override
    public UrlType getType() {
        return UrlType.GITHUB;
    }
}
