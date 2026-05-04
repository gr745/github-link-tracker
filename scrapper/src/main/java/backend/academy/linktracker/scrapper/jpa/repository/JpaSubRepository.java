package backend.academy.linktracker.scrapper.jpa.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.errors.AlreadyExistedException;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import backend.academy.linktracker.scrapper.jpa.entities.SubscriptionEntity;
import backend.academy.linktracker.scrapper.jpa.entities.TagEntity;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaSubRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public SubscriptionEntity saveJpa(Long chatExternalId, Long linkId) {
        int rows = entityManager
                .createNativeQuery("""
            INSERT INTO subscriptions (chat_id, link_id, last_check)
            SELECT :chatId, :linkId, :now
            WHERE NOT EXISTS (
                SELECT 1 FROM subscriptions WHERE chat_id = :chatId AND link_id = :linkId
            )
            """)
                .setParameter("chatId", chatExternalId)
                .setParameter("linkId", linkId)
                .setParameter("now", OffsetDateTime.now())
                .executeUpdate();

        if (rows == 0) {
            throw new AlreadyExistedException("Подписка уже существует");
        }

        return entityManager
                .createQuery(
                        "SELECT s FROM SubscriptionEntity s WHERE s.chat.chatId = :chatId AND s.link.id = :linkId",
                        SubscriptionEntity.class)
                .setParameter("chatId", chatExternalId)
                .setParameter("linkId", linkId)
                .getSingleResult();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getJpaSubsByTag(Long chatExternalId, String tagName) {
        List<SubscriptionEntity> subs = entityManager
                .createQuery("""
                SELECT DISTINCT s FROM SubscriptionEntity s
                JOIN FETCH s.link l
                JOIN FETCH s.tags all_t
                JOIN s.tags filter_t
                WHERE s.chat.chatId = :chatId
                AND filter_t.name = :tagName
                """, SubscriptionEntity.class)
                .setParameter("chatId", chatExternalId)
                .setParameter("tagName", tagName)
                .getResultList();

        return subs.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getJpaSubs(Long chatExternalId) {
        List<SubscriptionEntity> subs = entityManager
                .createQuery("""
                SELECT DISTINCT s FROM SubscriptionEntity s
                JOIN FETCH s.link l
                LEFT JOIN FETCH s.tags
                WHERE s.chat.chatId = :chatId
                """, SubscriptionEntity.class)
                .setParameter("chatId", chatExternalId)
                .getResultList();

        return subs.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getJpaSubsPaginated(Long chatExternalId, int offset, int limit) {
        List<SubscriptionEntity> subs = entityManager
                .createQuery("""
                SELECT DISTINCT s FROM SubscriptionEntity s
                JOIN FETCH s.link l
                LEFT JOIN FETCH s.tags
                WHERE s.chat.chatId = :chatId
                ORDER BY s.id
                """, SubscriptionEntity.class)
                .setParameter("chatId", chatExternalId)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();

        return subs.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public long countSubs(Long chatExternalId) {
        return entityManager
                .createQuery("""
                SELECT COUNT(DISTINCT s) FROM SubscriptionEntity s
                WHERE s.chat.chatId = :chatId
                """, Long.class)
                .setParameter("chatId", chatExternalId)
                .getSingleResult();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getJpaSubsByTagPaginated(Long chatExternalId, String tagName, int offset, int limit) {
        List<SubscriptionEntity> subs = entityManager
                .createQuery("""
                SELECT DISTINCT s FROM SubscriptionEntity s
                JOIN FETCH s.link l
                JOIN FETCH s.tags all_t
                JOIN s.tags filter_t
                WHERE s.chat.chatId = :chatId
                AND filter_t.name = :tagName
                ORDER BY s.id
                """, SubscriptionEntity.class)
                .setParameter("chatId", chatExternalId)
                .setParameter("tagName", tagName)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();

        return subs.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public long countSubsByTag(Long chatExternalId, String tagName) {
        return entityManager
                .createQuery("""
                SELECT COUNT(DISTINCT s) FROM SubscriptionEntity s
                JOIN s.tags t
                WHERE s.chat.chatId = :chatId
                AND t.name = :tagName
                """, Long.class)
                .setParameter("chatId", chatExternalId)
                .setParameter("tagName", tagName)
                .getSingleResult();
    }

    @Transactional
    public void deleteJpa(Long chatExternalId, String url) {

        var info = entityManager
                .createQuery(
                        "SELECT s.id, s.link.id FROM SubscriptionEntity s WHERE s.chat.chatId = :chatId AND s.link.url = :url",
                        Object[].class)
                .setParameter("chatId", chatExternalId)
                .setParameter("url", url)
                .getResultList()
                .stream()
                .findFirst()
                .orElseThrow(() -> new UnexistedException("Подписка не найдена"));

        Long subId = (Long) info[0];
        Long linkId = (Long) info[1];

        List<Long> tagIds = entityManager
                .createQuery("SELECT t.id FROM SubscriptionEntity s JOIN s.tags t WHERE s.id = :subId", Long.class)
                .setParameter("subId", subId)
                .getResultList();

        entityManager
                .createQuery("DELETE FROM SubscriptionEntity s WHERE s.id = :subId")
                .setParameter("subId", subId)
                .executeUpdate();

        if (!tagIds.isEmpty()) {
            entityManager.createQuery("""
            DELETE FROM TagEntity t
            WHERE t.id IN :ids
            AND NOT EXISTS (SELECT 1 FROM SubscriptionEntity s JOIN s.tags st WHERE st.id = t.id)
            """).setParameter("ids", tagIds).executeUpdate();
        }

        entityManager.createQuery("""
        DELETE FROM LinkEntity l
        WHERE l.id = :linkId
        AND NOT EXISTS (SELECT 1 FROM SubscriptionEntity s WHERE s.link.id = l.id)
        """).setParameter("linkId", linkId).executeUpdate();
    }

    @Transactional(readOnly = true)
    public List<String> findTagNames(Long chatExternalId, String url) {
        return entityManager
                .createQuery("""
            SELECT t.name
            FROM SubscriptionEntity s
            JOIN s.tags t
            WHERE s.chat.chatId = :chatId
              AND s.link.url = :url
            """, String.class)
                .setParameter("chatId", chatExternalId)
                .setParameter("url", url)
                .getResultList();
    }

    private LinkResponse mapToResponse(SubscriptionEntity s) {
        return new LinkResponse(
                s.getLink().getId(),
                s.getLink().getUrl(),
                s.getTags().stream().map(TagEntity::getName).toList());
    }

    public List<SubscriptionEntity> getJpaSubscriptionsByLinks(List<Link> links) {
        if (links.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> linkIds = links.stream().map(Link::id).toList();

        return entityManager
                .createQuery("SELECT s FROM SubscriptionEntity s WHERE s.link.id IN :ids", SubscriptionEntity.class)
                .setParameter("ids", linkIds)
                .getResultList();
    }

    public void updateLastChecks(List<Long> subIds, OffsetDateTime time) {
        if (subIds.isEmpty()) return;

        entityManager
                .createQuery("""
            UPDATE SubscriptionEntity s
            SET s.lastCheck = :time
            WHERE s.id IN (:ids)
            """)
                .setParameter("time", time)
                .setParameter("ids", subIds)
                .executeUpdate();
    }
}
