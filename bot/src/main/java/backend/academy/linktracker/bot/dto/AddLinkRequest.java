package backend.academy.linktracker.bot.dto;

import backend.academy.linktracker.bot.validation.ValidUri;
import java.util.List;

public record AddLinkRequest(@ValidUri String link, List<String> tags) {}
