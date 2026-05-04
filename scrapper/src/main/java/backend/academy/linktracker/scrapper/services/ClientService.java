package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.List;

public interface ClientService {
    boolean supports(String url);

    LinkResponse addLink(Long chatId, String url, List<String> tags);
}
