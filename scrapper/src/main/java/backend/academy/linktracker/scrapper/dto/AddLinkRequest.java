package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.validation.ValidUri;
import java.util.List;

public record AddLinkRequest(@ValidUri String link, List<String> tags) {}
