package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListCommand implements Command {
    private final ScrapperService scrapperService;

    @Override
    public String name() {
        return "/list";
    }

    @Override
    public String description() {
        return "показать все ссылки по тегу (отправляются несколькими сообщениями)";
    }

    @Override
    public String execute(IncomingMessage message) {
        String[] parts = message.text().split(" ", 2);

        String tag = parts.length > 1 ? parts[1].trim() : null;

        return scrapperService.getAllLinks(message.chatId(), tag);
    }
}
