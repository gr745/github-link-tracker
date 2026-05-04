package backend.academy.linktracker.scrapper.repo.jdbc;

import backend.academy.linktracker.scrapper.errors.AlreadyExistedException;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcChatRepository {
    private final JdbcClient jdbcClient;

    public JdbcChatRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void save(Long chatId) {
        int rows = jdbcClient.sql("""
                INSERT INTO chats (chat_id)
                VALUES (?)
                ON CONFLICT (chat_id) DO NOTHING
                """).param(chatId).update();

        if (rows == 0) {
            throw new AlreadyExistedException("Чат уже зарегистрирован");
        }
    }

    @Transactional
    public void deleteByChatId(Long chatId) {
        int deletedRows = jdbcClient
                .sql("DELETE FROM chats WHERE chat_id = ?")
                .param(chatId)
                .update();

        if (deletedRows == 0) {
            throw new UnexistedException("Чат не найден, возможно он уже удален");
        }
    }

    @Transactional(readOnly = true)
    public Optional<Long> findByChatId(Long chatId) {
        return jdbcClient
                .sql("SELECT id FROM chats WHERE chat_id = ?")
                .param(chatId)
                .query(Long.class)
                .optional();
    }

    @Transactional(readOnly = true)
    public boolean existsByChatId(Long chatId) {
        Integer count = jdbcClient
                .sql("SELECT COUNT(*) FROM chats WHERE chat_id = ?")
                .param(chatId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }
}
