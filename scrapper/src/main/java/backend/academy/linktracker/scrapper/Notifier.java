package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import java.util.List;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class Notifier {

    private final RestClient restClient;
    private final Random random = new Random();

    @Autowired
    public Notifier(RestClient.Builder restClientBuilder, @Value("${app.bot.base-url}") String botBaseUrl) {
        this.restClient = restClientBuilder.baseUrl(botBaseUrl).build();
    }

    public void notify(List<Long> chatIds, String url, String formattedMessage) {
        if (chatIds == null || chatIds.isEmpty()) {
            log.debug("No chat IDs provided, skipping notification");
            return;
        }

        if (formattedMessage == null || formattedMessage.trim().isEmpty()) {
            log.warn("Empty formatted message provided, skipping notification");
            return;
        }

        Long randomId = random.nextLong();

        LinkUpdate update = new LinkUpdate(randomId, url, formattedMessage, chatIds);

        try {
            restClient
                    .post()
                    .uri("/updates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(update)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        log.error(
                                "Error while notifying users, status: {}, body: {}",
                                response.getStatusCode(),
                                new String(response.getBody().readAllBytes()));
                        throw new RuntimeException("Error response from bot: " + response.getStatusCode());
                    })
                    .toBodilessEntity();

            log.info("Successfully notified {} users about update", chatIds.size());
            log.debug("Notification content: {}", formattedMessage);

        } catch (Exception e) {
            log.error("Error while notifying users: {}", e.getMessage());
            log.atDebug()
                    .addKeyValue("chatIds", chatIds)
                    .addKeyValue(
                            "formattedMessage", formattedMessage.substring(0, Math.min(100, formattedMessage.length())))
                    .addKeyValue("exception", e.getClass().getSimpleName())
                    .addKeyValue("message", e.getMessage())
                    .log("Exception while notifying about link update");
        }
    }

    public void notifySingleChat(Long chatId, String url, String formattedMessage) {
        if (chatId == null) {
            log.warn("Attempted to notify null chatId");
            return;
        }

        notify(List.of(chatId), url, formattedMessage);
    }
}
