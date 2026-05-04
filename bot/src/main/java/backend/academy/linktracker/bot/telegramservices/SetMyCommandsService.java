package backend.academy.linktracker.bot.telegramservices;

import backend.academy.linktracker.bot.dispatch.CommandRegistry;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SetMyCommandsService {
    private final TelegramBot bot;
    private final CommandRegistry commandRegistry;

    @EventListener(ContextRefreshedEvent.class)
    public void registerCommands() {
        List<BotCommand> commands = commandRegistry.getAllCommands().stream()
                .filter(s -> !s.name().equals("/unknown"))
                .map(cmd -> new BotCommand(cmd.name(), cmd.description()))
                .toList();

        SetMyCommands setMyCommands = new SetMyCommands(commands.toArray(new BotCommand[0]));
        bot.execute(setMyCommands);
    }
}
