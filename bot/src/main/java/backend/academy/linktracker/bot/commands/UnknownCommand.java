package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.BotState;
import backend.academy.linktracker.bot.dto.IncomingMessage;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnknownCommand implements Command {
    private final StateMachineService stateMachineService;
    private final ScrapperService toScrapperService;

    @Override
    public String name() {
        return "/unknown";
    }

    @Override
    public String execute(IncomingMessage message) {
        BotState state = stateMachineService.getState(message.chatId());

        if (state == null) {
            return getUnknownCommandMessage();
        }

        return switch (state) {
            case WAITING_FOR_ADD_LINK -> handleAddLink(message);
            case WAITING_FOR_TAGS -> handleAddTags(message);
        };
    }

    private String handleAddLink(IncomingMessage message) {
        stateMachineService.loadLink(message.chatId(), message.text());
        return "Задайте теги или напишите /skip";
    }

    private String handleAddTags(IncomingMessage message) {
        List<String> tags = parseTags(message.text());
        String response =
                toScrapperService.addLink(message.chatId(), stateMachineService.getLink(message.chatId()), tags);
        stateMachineService.delete(message.chatId());
        return response;
    }

    private String getUnknownCommandMessage() {
        return "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    }

    public List<String> parseTags(String tagsInput) {
        if (tagsInput == null || tagsInput.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(tagsInput.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public String description() {
        return "Нет описания";
    }
}
