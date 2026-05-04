package backend.academy.linktracker.scrapper.repo.jdbc;

import backend.academy.linktracker.scrapper.errors.ServerErrorException;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.services.UrlType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class JdbcLinkRepository {

    private final JdbcClient jdbcClient;

    @Transactional
    public Long saveIfAbsent(String url, String urlType) {
        jdbcClient
                .sql("""
                INSERT INTO links (url, url_type, last_scraped_at, fail_attempts)
                VALUES (:url, :type, :lastScrapedAt, 0)
                ON CONFLICT (url) DO NOTHING
                """)
                .param("url", url)
                .param("type", urlType)
                .param("lastScrapedAt", OffsetDateTime.now())
                .update();

        return findByUrl(url).orElseThrow(() -> new ServerErrorException("Ошибка сохранения ссылки GitHub: " + url));
    }

    @Transactional
    public void incrementFailAttempts(String url, int maxAttempts) {
        jdbcClient
                .sql("UPDATE links SET fail_attempts = fail_attempts + 1 WHERE url = :url")
                .param("url", url)
                .update();

        jdbcClient
                .sql("DELETE FROM links WHERE url = :url AND fail_attempts >= :max")
                .param("url", url)
                .param("max", maxAttempts)
                .update();
    }

    public Optional<Long> findByUrl(String url) {
        return jdbcClient
                .sql("SELECT id FROM links WHERE url = :url")
                .param("url", url)
                .query(Long.class)
                .optional();
    }

    public List<Link> getLinksBatch(int batchSize) {
        return jdbcClient
                .sql("""
            SELECT id, url, url_type, last_scraped_at
            FROM links
            ORDER BY last_scraped_at ASC NULLS FIRST
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """)
                .param("limit", batchSize)
                .query((rs, rowNum) -> new Link(
                        rs.getLong("id"),
                        rs.getString("url"),
                        UrlType.fromCode(rs.getString("url_type")),
                        rs.getObject("last_scraped_at", OffsetDateTime.class)))
                .list();
    }
}
