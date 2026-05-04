package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.validation.ValidUri;
import jakarta.validation.constraints.NotNull;

public record RemoveLinkRequest(@NotNull @ValidUri String link) {}
