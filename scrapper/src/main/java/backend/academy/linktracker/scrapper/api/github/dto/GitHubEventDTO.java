package backend.academy.linktracker.scrapper.api.github.dto;

import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import backend.academy.linktracker.scrapper.services.MessageFormatter;
import java.time.OffsetDateTime;
import lombok.Builder;

@Builder
public record GitHubEventDTO(
        Long id,
        int number,
        String title,
        String userLogin,
        OffsetDateTime createdAt,
        String type,
        String url,
        String bodyPreview)
        implements BaseEvent {
    public String formatWith(MessageFormatter formatter) {
        return formatter.formatEvent(this);
    }
}
