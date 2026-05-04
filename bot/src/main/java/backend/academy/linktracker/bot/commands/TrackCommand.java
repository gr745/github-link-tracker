package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackCommand implements Command {
    private final StateMachineService service;

    @Override
    public String name() {
        return "/track";
    }

    @Override
    public String description() {
        return "Начать отслеживание ссылки";
    }

    @Override
    public String execute(IncomingMessage message) {
        service.start(message.chatId());
        return "🔗 Отправьте ссылку для отслеживания:\n" + "(Поддерживаются GitHub и StackOverflow)\n"
                + "Или /cancel для отмены";
    }
}
