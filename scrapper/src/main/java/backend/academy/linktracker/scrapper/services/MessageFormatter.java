package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.api.github.dto.GitHubEventDTO;
import backend.academy.linktracker.scrapper.api.stack.dto.StackOverflowEventDTO;
import java.util.Set;

public interface MessageFormatter {
    String formatEvent(GitHubEventDTO event);

    String formatEvent(StackOverflowEventDTO event);

    String formatErrorReport(Set<ErrorLink> errors);
}
