package backend.academy.linktracker.scrapper.jpa.repository;

import backend.academy.linktracker.scrapper.errors.ServerErrorException;
import backend.academy.linktracker.scrapper.jpa.entities.LinkEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaLinkRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public LinkEntity saveIfAbsent(String url, String urlType) {

        entityManager
                .createNativeQuery("""
                INSERT INTO links (url, url_type, last_scraped_at,fail_attempts)
                VALUES (:url, :type, :lastScrapedAt, 0)
                ON CONFLICT (url) DO NOTHING
                """)
                .setParameter("url", url)
                .setParameter("type", urlType)
                .setParameter("lastScrapedAt", OffsetDateTime.now())
                .executeUpdate();

        return findByUrl(url)
                .orElseThrow(() -> new ServerErrorException("Не удалось сохранить или найти ссылку: " + url));
    }

    @Transactional
    public void incrementJpaFailAttempts(String url, int maxAttempts) {
        entityManager
                .createNativeQuery("UPDATE links SET fail_attempts = fail_attempts + 1 WHERE url = :url")
                .setParameter("url", url)
                .executeUpdate();

        entityManager
                .createNativeQuery("DELETE FROM links WHERE url=:url AND fail_attempts >= :max")
                .setParameter("url", url)
                .setParameter("max", maxAttempts)
                .executeUpdate();
    }

    @Transactional(readOnly = true)
    public Optional<LinkEntity> findByUrl(String url) {
        List<LinkEntity> results = entityManager
                .createQuery("SELECT l FROM LinkEntity l WHERE l.url = :url", LinkEntity.class)
                .setParameter("url", url)
                .getResultList();

        return results.stream().findFirst();
    }

    @Transactional
    public List<LinkEntity> getJpaLinksBatch(int batchSize) {
        return entityManager
                .createNativeQuery("""
            SELECT * FROM links
            ORDER BY last_scraped_at ASC NULLS FIRST
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, LinkEntity.class)
                .setParameter("limit", batchSize)
                .getResultList();
    }
}
