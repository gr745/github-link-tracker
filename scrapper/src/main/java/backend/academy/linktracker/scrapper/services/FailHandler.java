package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class FailHandler {
    private final Map<Long, Set<ErrorLink>> userErrors = new ConcurrentHashMap<>();

    public void handle(String url, List<Subscription> subs, Exception e) {
        ErrorLink error = new ErrorLink(url, e.getMessage());

        for (var sub : subs) {
            userErrors
                    .computeIfAbsent(sub.getChatId(), k -> ConcurrentHashMap.newKeySet())
                    .add(error);
        }
    }

    public synchronized Map<Long, Set<ErrorLink>> getAndClear() {
        Map<Long, Set<ErrorLink>> copy = new HashMap<>(userErrors);
        userErrors.clear();
        return copy;
    }
}
