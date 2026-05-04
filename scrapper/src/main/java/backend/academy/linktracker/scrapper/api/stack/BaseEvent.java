package backend.academy.linktracker.scrapper.api.stack;

import backend.academy.linktracker.scrapper.services.MessageFormatter;
import java.time.OffsetDateTime;

public interface BaseEvent {
    OffsetDateTime createdAt();

    String formatWith(MessageFormatter formatter);

    String url();
}
