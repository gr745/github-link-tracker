package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartCommand implements Command {
    private final StateMachineService service;
    private final ScrapperService toScrapperService;

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public String description() {
        return "Начать работу с ботом";
    }

    @Override
    public String execute(IncomingMessage message) {
        String response = toScrapperService.addChat(message.chatId());
        return response;
    }
}
