package backend.academy.linktracker.scrapper.api.stack.dto;

import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import backend.academy.linktracker.scrapper.services.MessageFormatter;
import java.time.OffsetDateTime;
import lombok.Builder;

@Builder
public record StackOverflowEventDTO(
        Long id,
        String questionTitle,
        String ownerName,
        OffsetDateTime createdAt,
        String bodyPreview,
        String type,
        String url)
        implements BaseEvent {
    @Override
    public String formatWith(MessageFormatter formatter) {
        return formatter.formatEvent(this);
    }
}
