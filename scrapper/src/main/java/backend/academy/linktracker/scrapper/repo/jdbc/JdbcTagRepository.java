package backend.academy.linktracker.scrapper.repo.jdbc;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class JdbcTagRepository {

    private final JdbcClient jdbcClient;

    @Transactional
    public void setTagsForSubscription(Long subscriptionId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) return;

        for (String name : tagNames) {
            jdbcClient.sql("""
                INSERT INTO tags (name)
                VALUES (:name)
                ON CONFLICT (name) DO NOTHING
                """).param("name", name).update();
        }

        List<Long> tagIds = jdbcClient
                .sql("SELECT id FROM tags WHERE name IN (:names)")
                .param("names", tagNames)
                .query(Long.class)
                .list();

        jdbcClient
                .sql("DELETE FROM subscriptions_tags WHERE subscription_id = :subId")
                .param("subId", subscriptionId)
                .update();

        for (Long tagId : tagIds) {
            jdbcClient
                    .sql("""
                INSERT INTO subscriptions_tags (subscription_id, tag_id)
                VALUES (:subId, :tagId)
                ON CONFLICT DO NOTHING
                """)
                    .param("subId", subscriptionId)
                    .param("tagId", tagId)
                    .update();
        }
    }
}
