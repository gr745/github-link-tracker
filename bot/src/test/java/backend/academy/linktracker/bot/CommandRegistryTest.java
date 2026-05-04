package backend.academy.linktracker.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.commands.CancelCommand;
import backend.academy.linktracker.bot.commands.Command;
import backend.academy.linktracker.bot.commands.HelpCommand;
import backend.academy.linktracker.bot.commands.ScrapperService;
import backend.academy.linktracker.bot.commands.SkipCommand;
import backend.academy.linktracker.bot.commands.StartCommand;
import backend.academy.linktracker.bot.commands.StateMachineService;
import backend.academy.linktracker.bot.commands.TrackCommand;
import backend.academy.linktracker.bot.commands.UnknownCommand;
import backend.academy.linktracker.bot.commands.UntrackCommand;
import backend.academy.linktracker.bot.dispatch.CommandRegistry;
import backend.academy.linktracker.bot.dto.CommandInfo;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommandRegistryTest {

    @Mock
    private Command command1;

    @Mock
    private Command command2;

    @Mock
    private Command unknownCommand;

    private CommandRegistry commandRegistry;

    @BeforeEach
    void setUp() {
        when(command1.name()).thenReturn("/test1");
        when(command2.name()).thenReturn("/test2");
        when(unknownCommand.name()).thenReturn("/unknown");

        List<Command> commands = List.of(command1, command2, unknownCommand);
        commandRegistry = new CommandRegistry(commands);
    }

    @Test
    void getCommand_ExistingCommand_ReturnsCommand() {

        Command result = commandRegistry.getCommand("/test1");

        assertThat(result).isEqualTo(command1);
    }

    @Test
    void getCommand_NonExistingCommand_ReturnsUnknownCommand() {

        Command result = commandRegistry.getCommand("/nonexistent");

        assertThat(result).isEqualTo(unknownCommand);
    }

    @Test
    void getAllCommands_ReturnsListOfCommandInfo() {

        when(command1.description()).thenReturn("Description 1");
        when(command2.description()).thenReturn("Description 2");

        List<CommandInfo> result = commandRegistry.getAllCommands();

        assertThat(result)
                .hasSize(3)
                .extracting(CommandInfo::name, CommandInfo::description)
                .containsExactlyInAnyOrder(
                        tuple("/test1", "Description 1"), tuple("/test2", "Description 2"), tuple("/unknown", null));
    }

    @Test
    void shouldMapCommandNamesToCorrectClasses() {

        StateMachineService stateMachineService = mock(StateMachineService.class);
        ScrapperService scrapperService = mock(ScrapperService.class);

        Command start = new StartCommand(stateMachineService, scrapperService);
        Command cancel = new CancelCommand(stateMachineService);
        Command skip = new SkipCommand(stateMachineService, scrapperService);
        Command track = new TrackCommand(stateMachineService);
        Command unknown = new UnknownCommand(stateMachineService, scrapperService);
        Command untrack = new UntrackCommand(stateMachineService, scrapperService);
        Command help = new HelpCommand(stateMachineService, List.of());
        CommandRegistry registry = new CommandRegistry(List.of(start, help, cancel, skip, track, unknown, untrack));

        assertInstanceOf(StartCommand.class, registry.getCommand("/start"));
        assertInstanceOf(HelpCommand.class, registry.getCommand("/help"));
        assertInstanceOf(CancelCommand.class, registry.getCommand("/cancel"));
        assertInstanceOf(SkipCommand.class, registry.getCommand("/skip"));
        assertInstanceOf(TrackCommand.class, registry.getCommand("/track"));
        assertInstanceOf(UnknownCommand.class, registry.getCommand("/stop"));
        assertInstanceOf(UntrackCommand.class, registry.getCommand("/untrack"));
    }
}
