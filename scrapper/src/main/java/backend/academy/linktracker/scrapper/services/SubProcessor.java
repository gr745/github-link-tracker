package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import backend.academy.linktracker.scrapper.repo.Repository;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubProcessor {

    private final Repository repository;
    private final FailHandler failHandler;
    private final MessageSender sender;
    private final MonitorRegistry registry;

    @Transactional(timeout = 300)
    public void processChunk(Link link, List<Subscription> chunk) {
        try {
            var monitor = registry.get(link.urlType());

            var allEvents = monitor.getEvents(link.url(), findMinLastCheck(chunk)).stream()
                    .sorted(Comparator.comparing(BaseEvent::createdAt))
                    .toList();

            if (allEvents.isEmpty()) return;

            var maxAt = allEvents.get(allEvents.size() - 1).createdAt();

            Map<BaseEvent, List<Subscription>> eventTasks = new LinkedHashMap<>();
            for (var event : allEvents) {
                for (var sub : chunk) {
                    if (event.createdAt().isAfter(sub.getLastCheck())) {
                        eventTasks
                                .computeIfAbsent(event, k -> new ArrayList<>())
                                .add(sub);
                    }
                }
            }

            eventTasks.forEach((event, recipients) -> sender.sendBulk(event, recipients));

            repository.updateLastCheck(chunk, maxAt);

        } catch (Exception e) {
            failHandler.handle(link.url(), chunk, e);
            repository.incrementFailAttempts(link.url());
        }
    }

    private OffsetDateTime findMinLastCheck(List<Subscription> subs) {
        return subs.stream()
                .map(Subscription::getLastCheck)
                .min(Comparator.naturalOrder())
                .orElse(OffsetDateTime.now());
    }
}
