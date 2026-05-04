package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.api.github.dto.GitHubEventDTO;
import backend.academy.linktracker.scrapper.api.stack.dto.StackOverflowEventDTO;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MessageFormatterServiceImpl implements MessageFormatter {

    private static final Logger log = LoggerFactory.getLogger(MessageFormatterServiceImpl.class);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withLocale(Locale.forLanguageTag("ru"))
            .withZone(ZoneId.of("Europe/Moscow"));

    @Override
    public String formatEvent(GitHubEventDTO event) {
        if (event == null) {
            log.warn("Attempted to format null GitHub event");
            return "⚠️ Ошибка: данные события GitHub отсутствуют";
        }

        boolean isPr = "pull request".equalsIgnoreCase(event.type()) || "PR".equalsIgnoreCase(event.type());
        String typeLabel = isPr ? "Pull Request" : "Issue";
        String emoji = isPr ? "🚀" : "📌";
        String urlPath = isPr ? "pull" : "issues";

        return String.format(
                "%s Новый %s: %s%n%n"
                        + "👤 Автор: %s%n"
                        + "📅 Дата: %s%n"
                        + "📝 Описание: %s%n%n"
                        + "🔗 [Открыть на GitHub](%s/%s/%d)",
                emoji,
                typeLabel,
                event.title(),
                event.userLogin(),
                formatTime(event.createdAt()),
                (event.bodyPreview() != null && !event.bodyPreview().isBlank())
                        ? event.bodyPreview()
                        : "Описание отсутствует",
                event.url(),
                urlPath,
                event.number());
    }

    @Override
    public String formatEvent(StackOverflowEventDTO event) {
        if (event == null) {
            log.warn("Attempted to format null StackOverflow event");
            return "⚠️ Ошибка: данные события StackOverflow отсутствуют";
        }

        boolean isAnswer = "ответ".equalsIgnoreCase(event.type()) || "answer".equalsIgnoreCase(event.type());
        String typeLabel = isAnswer ? "Ответ" : "Комментарий";
        String emoji = isAnswer ? "✅" : "💬";

        return String.format(
                "%s Новый %s в StackOverflow%n%n"
                        + "❓ Вопрос: %s%n"
                        + "👤 Автор: %s%n"
                        + "📅 Дата: %s%n"
                        + "📝 Текст: %s%n%n"
                        + "🔗 [Открыть на StackOverflow](%s)",
                emoji,
                typeLabel,
                event.questionTitle(),
                event.ownerName(),
                formatTime(event.createdAt()),
                (event.bodyPreview() != null && !event.bodyPreview().isBlank())
                        ? event.bodyPreview()
                        : "Текст отсутствует",
                event.url());
    }

    public String formatErrorReport(Set<ErrorLink> errors) {
        if (errors == null || errors.isEmpty()) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("⚠️ Произошли ошибки при обновлении ресурсов\n\n");

        for (ErrorLink error : errors) {
            builder.append("🔹 URL: ").append(error.url()).append("\n");
            builder.append("💬 Причина: ").append(error.message()).append("\n\n");
        }

        builder.append("Пожалуйста, проверьте доступность ссылок или попробуйте переподписаться.");

        return builder.toString();
    }

    private String formatTime(OffsetDateTime instant) {
        return instant == null ? "неизвестно" : TIME_FORMATTER.format(instant);
    }
}
