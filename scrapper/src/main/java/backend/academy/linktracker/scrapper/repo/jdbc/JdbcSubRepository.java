package backend.academy.linktracker.scrapper.repo.jdbc;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.errors.AlreadyExistedException;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcSubRepository {
    private final JdbcClient jdbcClient;

    public JdbcSubRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Transactional
    public Long save(Long chatExternalId, Long linkId) {
        int rows = jdbcClient
                .sql("""
                INSERT INTO subscriptions (chat_id, link_id, last_check)
                SELECT ?, ?, CURRENT_TIMESTAMP
                WHERE NOT EXISTS (
                    SELECT 1 FROM subscriptions WHERE chat_id = ? AND link_id = ?
                )
                """)
                .params(chatExternalId, linkId, chatExternalId, linkId)
                .update();

        if (rows == 0) {
            throw new AlreadyExistedException("Subscription already exists");
        }

        return jdbcClient
                .sql("SELECT id FROM subscriptions WHERE chat_id = ? AND link_id = ?")
                .params(chatExternalId, linkId)
                .query(Long.class)
                .single();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getSubsByTag(Long chatExternalId, String tagName) {
        return getSubsByTagPaginated(chatExternalId, tagName, null, null);
    }

    @Transactional(readOnly = true)
    public List<String> getTags(Long subId) {
        return jdbcClient
                .sql("""
            SELECT t.name
            FROM subscriptions s
            JOIN subscriptions_tags st ON s.id = st.subscription_id
            JOIN tags t ON st.tag_id = t.id
            WHERE s.id = :id
            """)
                .param("id", subId)
                .query((rs, n) -> rs.getString("name"))
                .list();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getSubs(Long chatExternalId) {
        return getSubsPaginated(chatExternalId, null, null);
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getSubsPaginated(Long chatExternalId, Integer offset, Integer limit) {
        boolean hasPagination = offset != null && limit != null;
        String sql = buildSubsQuery(hasPagination);

        var query = jdbcClient.sql(sql).param(chatExternalId);

        if (hasPagination) {
            query = query.params(limit, offset);
        }

        return query.query(this::mapLinkResponse).list();
    }

    @Transactional(readOnly = true)
    public long countSubs(Long chatExternalId) {
        return jdbcClient
                .sql("SELECT COUNT(*) FROM subscriptions WHERE chat_id = ?")
                .param(chatExternalId)
                .query(Long.class)
                .single();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getSubsByTagPaginated(
            Long chatExternalId, String tagName, Integer offset, Integer limit) {
        boolean hasPagination = offset != null && limit != null;
        String sql = buildSubsByTagQuery(hasPagination);

        var query = jdbcClient.sql(sql).params(chatExternalId, tagName);

        if (hasPagination) {
            query = query.params(limit, offset);
        }

        return query.query(this::mapLinkResponseWithTags).list();
    }

    @Transactional(readOnly = true)
    public long countSubsByTag(Long chatExternalId, String tagName) {
        return jdbcClient
                .sql("""
                SELECT COUNT(DISTINCT s.id)
                FROM subscriptions s
                JOIN subscriptions_tags st ON s.id = st.subscription_id
                JOIN tags t ON st.tag_id = t.id
                WHERE s.chat_id = ? AND t.name = ?
                """)
                .params(chatExternalId, tagName)
                .query(Long.class)
                .single();
    }

    @Transactional
    public void delete(Long chatExternalId, String url) {
        var subInfo = jdbcClient
                .sql("""
            SELECT s.id as sub_id, s.link_id
            FROM subscriptions s
            JOIN links l ON s.link_id = l.id
            WHERE s.chat_id = ? AND l.url = ?
            """)
                .params(chatExternalId, url)
                .query((rs, rowNum) -> new long[] {rs.getLong("sub_id"), rs.getLong("link_id")})
                .optional()
                .orElseThrow(() -> new UnexistedException("Subscription not found"));

        long subId = subInfo[0];
        long linkId = subInfo[1];

        jdbcClient.sql("DELETE FROM subscriptions WHERE id = ?").param(subId).update();

        jdbcClient.sql("""
            DELETE FROM tags
            WHERE id IN (SELECT tag_id FROM subscriptions_tags WHERE subscription_id = ?)
              AND id NOT IN (SELECT tag_id FROM subscriptions_tags)
            """).param(subId).update();

        jdbcClient.sql("""
            DELETE FROM links
            WHERE id = ?
              AND NOT EXISTS (SELECT 1 FROM subscriptions WHERE link_id = ?)
            """).params(linkId, linkId).update();
    }

    @Transactional(readOnly = true)
    public List<String> findTagNames(Long chatExternalId, String url) {
        return jdbcClient
                .sql("""
                SELECT t.name
                FROM subscriptions s
                JOIN links l ON s.link_id = l.id
                JOIN subscriptions_tags st ON s.id = st.subscription_id
                JOIN tags t ON st.tag_id = t.id
                WHERE s.chat_id = ? AND l.url = ?
                """)
                .params(chatExternalId, url)
                .query(String.class)
                .list();
    }

    public List<Subscription> getSubscriptionsByLinks(List<Link> links) {
        if (links.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> linkIds = links.stream().map(Link::id).toList();

        return jdbcClient
                .sql("""
            SELECT s.id, s.chat_id, s.link_id, s.last_check
            FROM subscriptions s
            WHERE s.link_id IN (:ids)
            """)
                .param("ids", linkIds)
                .query((rs, rowNum) -> new Subscription(
                        rs.getObject("last_check", OffsetDateTime.class),
                        rs.getLong("id"),
                        rs.getLong("chat_id"),
                        rs.getLong("link_id")))
                .list();
    }

    public void updateLastChecks(List<Long> subIds, OffsetDateTime time) {
        if (subIds.isEmpty()) return;

        jdbcClient.sql("""
            UPDATE subscriptions
            SET last_check = :time
            WHERE id IN (:ids)
            """).param("time", time).param("ids", subIds).update();
    }

    @SuppressWarnings("unused")
    private LinkResponse mapLinkResponse(ResultSet rs, int rowNum) throws SQLException {
        Long linkId = rs.getLong("id");
        String url = rs.getString("url");
        Array sqlArray = rs.getArray("tags");
        List<String> tags = extractTagsFromArray(sqlArray);
        return new LinkResponse(linkId, url, tags);
    }

    @SuppressWarnings("unused")
    private LinkResponse mapLinkResponseWithTags(ResultSet rs, int rowNum) throws SQLException {
        Long linkId = rs.getLong("id");
        String url = rs.getString("url");
        Array sqlArray = rs.getArray("tags");
        List<String> tags = extractTagsFromArray(sqlArray);
        return new LinkResponse(linkId, url, tags);
    }

    private List<String> extractTagsFromArray(Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return List.of();
        }
        String[] tagArray = (String[]) sqlArray.getArray();
        return tagArray != null ? List.of(tagArray) : List.of();
    }

    private String buildSubsQuery(boolean withPagination) {
        String baseQuery = """
                SELECT l.id, l.url,
                       COALESCE(
                           (SELECT array_agg(t.name)
                            FROM tags t
                            JOIN subscriptions_tags st ON t.id = st.tag_id
                            WHERE st.subscription_id = s.id),
                           '{}'::text[]
                       ) as tags
                FROM subscriptions s
                JOIN links l ON s.link_id = l.id
                WHERE s.chat_id = ?
                """;

        if (withPagination) {
            return baseQuery + " ORDER BY s.id LIMIT ? OFFSET ?";
        }
        return baseQuery;
    }

    private String buildSubsByTagQuery(boolean withPagination) {
        String baseQuery = """
                SELECT l.id, l.url, array_agg(t_all.name) as tags
                FROM links l
                JOIN subscriptions s ON l.id = s.link_id
                JOIN subscriptions_tags st_filter ON s.id = st_filter.subscription_id
                JOIN tags t_filter ON st_filter.tag_id = t_filter.id
                JOIN subscriptions_tags st_all ON s.id = st_all.subscription_id
                JOIN tags t_all ON st_all.tag_id = t_all.id
                WHERE s.chat_id = ? AND t_filter.name = ?
                GROUP BY l.id, l.url
                """;

        if (withPagination) {
            return baseQuery + " ORDER BY l.id LIMIT ? OFFSET ?";
        }
        return baseQuery;
    }
}
