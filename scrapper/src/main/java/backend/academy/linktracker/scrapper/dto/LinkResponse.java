package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.validation.ValidUri;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LinkResponse(@NotNull Long id, @ValidUri String url, List<String> tags) {}
