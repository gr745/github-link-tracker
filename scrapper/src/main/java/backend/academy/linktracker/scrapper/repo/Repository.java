package backend.academy.linktracker.scrapper.repo;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import java.time.OffsetDateTime;
import java.util.List;

public interface Repository {
    void registerChat(Long chatId);

    void deleteChat(Long chatId);

    LinkResponse addSubscription(Long chatId, String url, List<String> tags, String type);

    LinkResponse deleteSubscription(Long chatId, String link);

    ListLinksResponse getSubsByTag(Long chatId, String tag, int offset, int limit);

    ListLinksResponse getSubs(Long chatId, int offset, int limit);

    void incrementFailAttempts(String url);

    List<Subscription> getSubscriptionsBatch(List<Link> links);

    List<Link> getLinkBatch(int size);

    void updateLastCheck(List<Subscription> subs, OffsetDateTime time);

    default ListLinksResponse getSubsByTag(Long chatId, String tag) {
        return getSubsByTag(chatId, tag, 0, 1000).toLegacyResponse();
    }

    default ListLinksResponse getSubs(Long chatId) {
        return getSubs(chatId, 0, 1000).toLegacyResponse();
    }
}
