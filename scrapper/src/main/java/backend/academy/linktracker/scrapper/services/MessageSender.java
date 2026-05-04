package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.Notifier;
import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageSender {
    private final Notifier notifier;
    private final MessageFormatter formatter;

    public void sendFailReport(Map<Long, Set<ErrorLink>> setMap) {
        setMap.forEach((chatId, s) -> notifier.notifySingleChat(chatId, "", formatter.formatErrorReport(s)));
    }

    public void sendBulk(BaseEvent event, List<Subscription> recipients) {
        List<Long> ids = recipients.stream().map(s -> s.getChatId()).toList();

        String message = event.formatWith(formatter);

        notifier.notify(ids, event.url(), message);
    }
}
