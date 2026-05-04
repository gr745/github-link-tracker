package backend.academy.linktracker.scrapper.jpa.repository;

import backend.academy.linktracker.scrapper.errors.AlreadyExistedException;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import backend.academy.linktracker.scrapper.jpa.entities.ChatEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaChatRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void saveJpa(Long chatId) {
        int rows =
                entityManager.createNativeQuery("""
                INSERT INTO chats (chat_id)
                VALUES (:id)
                ON CONFLICT (chat_id) DO NOTHING
                """).setParameter("id", chatId).executeUpdate();

        if (rows == 0) {
            throw new AlreadyExistedException("Чат уже зарегистрирован");
        }
    }

    @Transactional
    public void deleteJpaByChatId(Long chatId) {
        int deletedRows = entityManager
                .createQuery("DELETE FROM ChatEntity c WHERE c.chatId = :id")
                .setParameter("id", chatId)
                .executeUpdate();

        if (deletedRows == 0) {
            throw new UnexistedException("Чат не найден, возможно он уже удален");
        }
    }

    @Transactional(readOnly = true)
    public Optional<ChatEntity> findByChatId(Long chatId) {
        return entityManager
                .createQuery("SELECT c FROM ChatEntity c WHERE c.chatId = :id", ChatEntity.class)
                .setParameter("id", chatId)
                .getResultList()
                .stream()
                .findFirst();
    }
}
