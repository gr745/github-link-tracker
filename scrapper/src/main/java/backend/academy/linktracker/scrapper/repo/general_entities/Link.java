package backend.academy.linktracker.scrapper.repo.general_entities;

import backend.academy.linktracker.scrapper.services.UrlType;
import java.time.OffsetDateTime;

public record Link(Long id, String url, UrlType urlType, OffsetDateTime lastScrapedAt) {}
