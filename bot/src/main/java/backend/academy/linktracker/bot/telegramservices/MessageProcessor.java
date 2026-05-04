package backend.academy.linktracker.bot.telegramservices;

import backend.academy.linktracker.bot.commands.Command;
import backend.academy.linktracker.bot.dispatch.CommandRegistry;
import backend.academy.linktracker.bot.dto.IncomingMessage;
import backend.academy.linktracker.bot.mapping.UpdateMapper;
import backend.academy.linktracker.bot.repo.StateMachine;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MessageProcessor {

    private final TelegramBot bot;
    private final CommandRegistry commandRegistry;
    private final UpdateMapper updateMapper;
    private final StateMachine sessionStorage;

    public MessageProcessor(
            TelegramBot bot, CommandRegistry commandRegistry, UpdateMapper updateMapper, StateMachine sessionStorage) {
        this.bot = bot;
        this.commandRegistry = commandRegistry;
        this.updateMapper = updateMapper;
        this.sessionStorage = sessionStorage;
    }

    public void process(Update update) {
        IncomingMessage message = updateMapper.from(update);

        Command command = commandRegistry.getCommand(message.text());

        String response = command.execute(message);

        bot.execute(new SendMessage(message.chatId(), response));
    }
}
