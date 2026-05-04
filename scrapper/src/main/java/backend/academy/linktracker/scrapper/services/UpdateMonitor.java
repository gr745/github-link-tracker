package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import java.time.OffsetDateTime;
import java.util.List;

public interface UpdateMonitor<T extends BaseEvent> {
    List<T> getEvents(String url, OffsetDateTime since);

    UrlType getType();
}
