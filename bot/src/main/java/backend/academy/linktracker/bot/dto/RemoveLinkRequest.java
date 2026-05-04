package backend.academy.linktracker.bot.dto;

import backend.academy.linktracker.bot.validation.ValidUri;
import jakarta.validation.constraints.NotNull;

public record RemoveLinkRequest(@NotNull @ValidUri String link) {}
