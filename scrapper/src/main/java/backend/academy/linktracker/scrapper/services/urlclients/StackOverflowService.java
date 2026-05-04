package backend.academy.linktracker.scrapper.services.urlclients;

import backend.academy.linktracker.scrapper.api.stack.StackOverflowMonitor;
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
public class StackOverflowService implements ClientService {

    private final StackOverflowMonitor stackOverflowMonitor;
    private final Repository repository;

    private static final Pattern STACKOVERFLOW_URL_PATTERN =
            Pattern.compile("https?://(?:www\\.)?stackoverflow\\.com/questions/(\\d+)");

    @Override
    public boolean supports(String url) {
        return STACKOVERFLOW_URL_PATTERN.matcher(url).find();
    }

    public LinkResponse addLink(Long chatId, String url, List<String> tags) {
        stackOverflowMonitor.fetchInitialData(url);
        return repository.addSubscription(chatId, url, tags, "stack");
    }
}
