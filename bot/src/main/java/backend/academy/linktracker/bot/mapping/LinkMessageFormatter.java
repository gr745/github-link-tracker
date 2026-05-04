package backend.academy.linktracker.bot.mapping;

import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LinkMessageFormatter {

    public String formatLinks(ListLinksResponse response) {

        StringBuilder sb = new StringBuilder("Ваши ссылки:\n\n");

        List<LinkResponse> links = response.links();

        for (int i = 0; i < links.size(); i++) {

            LinkResponse link = links.get(i);

            sb.append(i + 1).append(". ").append(link.url()).append("\n");

            if (link.tags() != null && !link.tags().isEmpty()) {
                sb.append("  Теги: ").append(String.join(", ", link.tags())).append("\n");
            }

            sb.append("\n");
        }

        sb.append("Всего: ").append(response.size());

        return sb.toString();
    }

    public String formatAdd(LinkResponse link) {

        StringBuilder sb = new StringBuilder("Ссылка успешно добавлена!\n\n");

        sb.append(link.url()).append("\n");

        if (link.tags() == null || link.tags().isEmpty()) {
            sb.append("Теги: не указаны");
        } else {
            sb.append("Теги: ").append(String.join(", ", link.tags()));
        }

        return sb.toString();
    }
}
