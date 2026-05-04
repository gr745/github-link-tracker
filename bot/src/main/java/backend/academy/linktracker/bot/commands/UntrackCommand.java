package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackCommand implements Command {
    private final StateMachineService service;
    private final ScrapperService scrapperService;

    public String name() {
        return "/untrack";
    }

    public String description() {
        return "Команда для удаления ссылки";
    }

    @Override
    public String execute(IncomingMessage message) {
        String[] parts = message.text().split(" ", 2);

        if (parts.length < 2) {
            return "Укажите ссылку: /untrack <link>";
        }

        String link = parts[1].trim();

        return scrapperService.deleteLink(message.chatId(), link);
    }
}
