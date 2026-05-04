package backend.academy.linktracker.scrapper.repo.raw;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import backend.academy.linktracker.scrapper.repo.Repository;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import backend.academy.linktracker.scrapper.repo.jdbc.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "jdbc")
public class JdbcRepository implements Repository {
    @Value("${app.max-attempts:3}")
    private int maxAttempts;

    private final JdbcChatRepository chatRepository;
    private final JdbcLinkRepository linkRepository;
    private final JdbcSubRepository subRepository;
    private final JdbcTagRepository tagRepository;

    public void registerChat(Long chatId) {
        chatRepository.save(chatId);
    }

    public void deleteChat(Long chatId) {
        chatRepository.deleteByChatId(chatId);
    }

    @Transactional
    public LinkResponse addSubscription(Long chatId, String url, List<String> tags, String urlType) {
        chatRepository.findByChatId(chatId).orElseThrow(() -> new UnexistedException("Чат не зарегистрирован"));

        Long linkId = linkRepository.saveIfAbsent(url, urlType);

        Long subId = subRepository.save(chatId, linkId);

        if (tags != null && !tags.isEmpty()) {
            tagRepository.setTagsForSubscription(subId, tags);
        }

        return new LinkResponse(subId, url, subRepository.getTags(subId));
    }

    @Transactional
    public LinkResponse deleteSubscription(Long chatId, String link) {
        List<String> tags = subRepository.findTagNames(chatId, link);
        subRepository.delete(chatId, link);
        return new LinkResponse(chatId, link, tags);
    }

    public ListLinksResponse getSubsByTag(Long chatId, String tag) {
        List<LinkResponse> list = subRepository.getSubsByTag(chatId, tag);
        return new ListLinksResponse(list, list.size());
    }

    public ListLinksResponse getSubs(Long chatId) {
        List<LinkResponse> list = subRepository.getSubs(chatId);
        return new ListLinksResponse(list, list.size());
    }

    @Override
    public ListLinksResponse getSubsByTag(Long chatId, String tag, int offset, int limit) {
        List<LinkResponse> list = subRepository.getSubsByTagPaginated(chatId, tag, offset, limit);
        long total = subRepository.countSubsByTag(chatId, tag);
        boolean hasNext = (offset + limit) < total;
        return ListLinksResponse.paginated(list, (int) total, offset, limit, hasNext);
    }

    @Override
    public ListLinksResponse getSubs(Long chatId, int offset, int limit) {
        List<LinkResponse> list = subRepository.getSubsPaginated(chatId, offset, limit);
        long total = subRepository.countSubs(chatId);
        boolean hasNext = (offset + limit) < total;
        return ListLinksResponse.paginated(list, (int) total, offset, limit, hasNext);
    }

    public void incrementFailAttempts(String url) {
        linkRepository.incrementFailAttempts(url, maxAttempts);
    }

    @Override
    public List<Subscription> getSubscriptionsBatch(List<Link> links) {
        return subRepository.getSubscriptionsByLinks(links);
    }

    @Override
    public List<Link> getLinkBatch(int size) {
        return linkRepository.getLinksBatch(size);
    }

    @Override
    public void updateLastCheck(List<Subscription> subs, OffsetDateTime time) {
        var subIds = subs.stream().map(s -> s.getSubId()).toList();
        subRepository.updateLastChecks(subIds, time);
    }
}
