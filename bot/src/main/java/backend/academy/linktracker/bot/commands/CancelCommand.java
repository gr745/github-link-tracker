package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.BotState;
import backend.academy.linktracker.bot.dto.IncomingMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CancelCommand implements Command {

    private final StateMachineService service;

    @Override
    public String name() {
        return "/cancel";
    }

    @Override
    public String description() {
        return "Отменить текущее действие";
    }

    @Override
    public String execute(IncomingMessage message) {
        BotState state = service.getState(message.chatId());
        if (state == null) {
            return "Нет активного действия для отмены.";
        } else {
            service.delete(message.chatId());
            return "Действие отменено";
        }
    }
}
