package backend.academy.linktracker.bot.dispatch;

import backend.academy.linktracker.bot.commands.Command;
import backend.academy.linktracker.bot.dto.CommandInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CommandRegistry {

    private final Map<String, Command> commands = new HashMap<>();
    private final Command unknownCommand;

    public CommandRegistry(List<Command> statefulCommands) {
        statefulCommands.forEach(cmd -> {
            this.commands.put(cmd.name(), cmd);
            log.info("Registered stateful command: {}", cmd.name());
        });
        unknownCommand = commands.get("/unknown");
    }

    public Command getCommand(String text) {
        String commandName = text.split(" ")[0];
        return commands.getOrDefault(commandName, unknownCommand);
    }

    public List<CommandInfo> getAllCommands() {
        List<CommandInfo> commands = new ArrayList<>();
        this.commands.forEach((name, cmd) -> commands.add(new CommandInfo(name, cmd.description())));
        return commands;
    }
}
