package backend.academy.linktracker.bot.repo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class CurrentLinkStorage {
    private final Map<Long, String> storage = new ConcurrentHashMap<>();

    public void saveOrUpdateCurrentLink(Long id, String link) {
        storage.put(id, link);
    }

    public String getCurrentLink(Long id) {
        return storage.get(id);
    }

    public void remove(Long id) {
        storage.remove(id);
    }
}
