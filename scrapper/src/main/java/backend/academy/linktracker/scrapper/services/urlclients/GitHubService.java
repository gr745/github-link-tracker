package backend.academy.linktracker.scrapper.services.urlclients;

import backend.academy.linktracker.scrapper.api.github.GithubMonitor;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.repo.Repository;
import backend.academy.linktracker.scrapper.services.ClientService;
import java.util.List;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubService implements ClientService {

    private static final Pattern REPO_PATTERN = Pattern.compile("https?://(www\\.)?github\\.com/[\\w.-]+/[\\w.-]+/?");

    private final GithubMonitor githubMonitor;
    private final Repository repository;

    @Override
    public boolean supports(String url) {
        return REPO_PATTERN.matcher(url).find();
    }

    public LinkResponse addLink(Long chatId, String url, List<String> tags) {
        githubMonitor.checkLink(url);
        return repository.addSubscription(chatId, url, tags, "github");
    }
}
