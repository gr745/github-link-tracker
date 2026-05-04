package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.IncomingMessage;

public interface Command {
    String name();

    String description();

    String execute(IncomingMessage message);
}
