package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements Command {

    private final StateMachineService service;
    private final List<Command> commands;

    public HelpCommand(StateMachineService service, List<Command> commands) {
        this.service = service;
        this.commands = commands;
    }

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public String description() {
        return "Нет описания";
    }

    @Override
    public String execute(IncomingMessage message) {
        String commandsStr = commands.stream()
                .map(Command::name)
                .filter(name -> !name.equals("/unknown"))
                .sorted()
                .reduce((a, b) -> a + " " + b)
                .orElse("");

        return "Команды " + commandsStr + " доступны";
    }
}
