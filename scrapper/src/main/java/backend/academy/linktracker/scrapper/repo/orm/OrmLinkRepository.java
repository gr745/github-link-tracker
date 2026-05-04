package backend.academy.linktracker.scrapper.repo.orm;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import backend.academy.linktracker.scrapper.jpa.entities.LinkEntity;
import backend.academy.linktracker.scrapper.jpa.entities.SubscriptionEntity;
import backend.academy.linktracker.scrapper.jpa.entities.TagEntity;
import backend.academy.linktracker.scrapper.jpa.repository.JpaChatRepository;
import backend.academy.linktracker.scrapper.jpa.repository.JpaLinkRepository;
import backend.academy.linktracker.scrapper.jpa.repository.JpaSubRepository;
import backend.academy.linktracker.scrapper.jpa.repository.JpaTagRepository;
import backend.academy.linktracker.scrapper.repo.Repository;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import backend.academy.linktracker.scrapper.services.UrlType;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "orm")
public class OrmLinkRepository implements Repository {

    @Value("${app.max-attempts:3}")
    private int maxAttempts;

    private final JpaChatRepository chatRepository;
    private final JpaLinkRepository linkRepository;
    private final JpaSubRepository subRepository;
    private final JpaTagRepository tagRepository;

    public void registerChat(Long chatId) {
        chatRepository.saveJpa(chatId);
    }

    public void deleteChat(Long chatId) {
        chatRepository.deleteJpaByChatId(chatId);
    }

    @Transactional
    public LinkResponse addSubscription(Long chatId, String url, List<String> tags, String type) {
        chatRepository.findByChatId(chatId).orElseThrow(() -> new UnexistedException("Чат не зарегистрирован"));

        LinkEntity link = linkRepository.saveIfAbsent(url, type);

        SubscriptionEntity sub = subRepository.saveJpa(chatId, link.getId());

        if (tags != null && !tags.isEmpty()) {
            sub.setTags(tagRepository.getOrCreateTags(tags));
        }

        return new LinkResponse(
                link.getId(),
                link.getUrl(),
                sub.getTags() != null
                        ? sub.getTags().stream().map(TagEntity::getName).toList()
                        : List.of());
    }

    @Transactional
    public LinkResponse deleteSubscription(Long chatId, String link) {
        List<String> tags = subRepository.findTagNames(chatId, link);
        subRepository.deleteJpa(chatId, link);
        return new LinkResponse(chatId, link, tags);
    }

    public ListLinksResponse getSubsByTag(Long chatId, String tag) {
        List<LinkResponse> list = subRepository.getJpaSubsByTag(chatId, tag);
        return new ListLinksResponse(list, list.size());
    }

    public ListLinksResponse getSubs(Long chatId) {
        List<LinkResponse> list = subRepository.getJpaSubs(chatId);
        return new ListLinksResponse(list, list.size());
    }

    @Override
    public ListLinksResponse getSubsByTag(Long chatId, String tag, int offset, int limit) {
        List<LinkResponse> list = subRepository.getJpaSubsByTagPaginated(chatId, tag, offset, limit);
        long total = subRepository.countSubsByTag(chatId, tag);
        boolean hasNext = (offset + limit) < total;
        return ListLinksResponse.paginated(list, (int) total, offset, limit, hasNext);
    }

    @Override
    public ListLinksResponse getSubs(Long chatId, int offset, int limit) {
        List<LinkResponse> list = subRepository.getJpaSubsPaginated(chatId, offset, limit);
        long total = subRepository.countSubs(chatId);
        boolean hasNext = (offset + limit) < total;
        return ListLinksResponse.paginated(list, (int) total, offset, limit, hasNext);
    }

    public void incrementFailAttempts(String url) {
        linkRepository.incrementJpaFailAttempts(url, maxAttempts);
    }

    @Override
    public List<Subscription> getSubscriptionsBatch(List<Link> links) {
        return subRepository.getJpaSubscriptionsByLinks(links).stream()
                .map(s -> new Subscription(
                        s.getLastCheck(),
                        s.getId(),
                        s.getChat().getChatId(),
                        s.getLink().getId()))
                .toList();
    }

    @Override
    public List<Link> getLinkBatch(int size) {
        return linkRepository.getJpaLinksBatch(size).stream()
                .map(s -> new Link(s.getId(), s.getUrl(), UrlType.fromCode(s.getUrlType()), s.getLastScrapedAt()))
                .toList();
    }

    @Override
    public void updateLastCheck(List<Subscription> subs, OffsetDateTime time) {
        var subIds = subs.stream().map(s -> s.getSubId()).toList();
        subRepository.updateLastChecks(subIds, time);
    }
}
