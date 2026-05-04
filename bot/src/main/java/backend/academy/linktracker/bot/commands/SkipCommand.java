package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.BotState;
import backend.academy.linktracker.bot.dto.IncomingMessage;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SkipCommand implements Command {
    private final StateMachineService service;
    private final ScrapperService toScrapperService;

    public String name() {
        return "/skip";
    }

    public String description() {
        return "Команда для пропуска тегов";
    }

    public String execute(IncomingMessage message) {
        BotState state = service.getState(message.chatId());
        if (state == BotState.WAITING_FOR_TAGS) {
            String url = service.getLink(message.chatId());
            service.delete(message.chatId());
            return toScrapperService.addLink(message.chatId(), url, Collections.emptyList());
        } else {
            return "Некорректная команда в этом случае";
        }
    }
}
