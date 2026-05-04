package backend.academy.linktracker.scrapper.api.stack;

import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiAnswer;
import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiComment;
import backend.academy.linktracker.scrapper.api.stack.dto.StackOverflowEventDTO;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Component;

@Component
public class StackMapper {

    public StackOverflowEventDTO mapToDto(ApiAnswer api, String title) {
        return StackOverflowEventDTO.builder()
                .id(api.answerId())
                .questionTitle(title)
                .ownerName(api.owner() != null ? api.owner().displayName() : "Unknown")
                .createdAt(OffsetDateTime.ofInstant(Instant.ofEpochSecond(api.creationDate()), ZoneOffset.UTC))
                .bodyPreview(truncate(api.body()))
                .type("Answer")
                .url("https://stackoverflow.com/a/" + api.answerId())
                .build();
    }

    public StackOverflowEventDTO mapToDto(ApiComment api, String title, long questionId) {
        return StackOverflowEventDTO.builder()
                .id(api.commentId())
                .questionTitle(title)
                .ownerName(api.owner() != null ? api.owner().displayName() : "Unknown")
                .createdAt(OffsetDateTime.ofInstant(Instant.ofEpochSecond(api.creationDate()), ZoneOffset.UTC))
                .bodyPreview(truncate(api.body()))
                .type("Comment")
                .url(String.format(
                        "https://stackoverflow.com/questions/%d#comment%d_%d", questionId, api.commentId(), questionId))
                .build();
    }

    private String truncate(String text) {
        if (text == null) return "";
        String cleanText = text.replaceAll("<[^>]*>", "").strip();
        return cleanText.length() <= 200 ? cleanText : cleanText.substring(0, 200) + "...";
    }
}
