package backend.academy.linktracker.scrapper.repo.general_entities;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Subscription {
    private OffsetDateTime lastCheck;
    private Long subId;
    private Long chatId;
    private Long linkId;
}
