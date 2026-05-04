package backend.academy.linktracker.bot.repo;

import backend.academy.linktracker.bot.BotState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class StateMachine {
    private final Map<Long, BotState> sessions = new ConcurrentHashMap<>();

    public BotState getState(Long chatId) {
        return sessions.get(chatId);
    }

    public void setState(Long chatId, BotState state) {
        sessions.put(chatId, state);
    }

    public void start(Long chatId) {
        sessions.put(chatId, BotState.WAITING_FOR_ADD_LINK);
    }

    public void loadTags(Long chatId) {
        sessions.put(chatId, BotState.WAITING_FOR_TAGS);
    }

    public void delete(Long chatId) {
        sessions.remove(chatId);
    }
}
