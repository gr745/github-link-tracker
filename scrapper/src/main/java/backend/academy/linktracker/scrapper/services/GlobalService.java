package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.errors.BadRequestException;
import backend.academy.linktracker.scrapper.repo.Repository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GlobalService {
    private final Repository repository;
    private final List<ClientService> services;

    public ListLinksResponse getLinks(Long chatId, String tag) {
        if (StringUtils.isBlank(tag)) {
            return repository.getSubs(chatId);
        }
        return repository.getSubsByTag(chatId, tag);
    }

    public ListLinksResponse getLinksPaginated(Long chatId, String tag, int offset, int limit) {
        if (StringUtils.isBlank(tag)) {
            return repository.getSubs(chatId, offset, limit);
        }
        return repository.getSubsByTag(chatId, tag, offset, limit);
    }

    public LinkResponse addLink(Long chatId, AddLinkRequest request) {
        ClientService service = services.stream()
                .filter(s -> s.supports(request.link()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Неподдерживаемая ссылка"));
        return service.addLink(chatId, request.link(), request.tags());
    }

    public LinkResponse deleteLink(Long chatId, RemoveLinkRequest request) {
        return repository.deleteSubscription(chatId, request.link());
    }
}
